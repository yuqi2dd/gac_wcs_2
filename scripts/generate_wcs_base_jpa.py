from __future__ import annotations

import csv
import keyword
import re
from collections import OrderedDict
from dataclasses import dataclass, field
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
HBM_ROOTS = (
    ROOT / "WCS" / "frame" / "workbench" / "entities" / "generated",
    ROOT / "WCS" / "src" / "workbench" / "app" / "cc" / "entities" / "generated",
    ROOT / "WCS" / "src" / "net" / "atos" / "wcs" / "entity",
    ROOT / "WCS" / "css_src" / "workbench" / "apps" / "css" / "entities" / "generated",
)
TARGET_ROOT = ROOT / "wcs_backend" / "wcs_base" / "src" / "main" / "java"
TARGET_PACKAGE_ROOT = "com.worldline.wcs.base.jpa"
LEDGER_PATH = ROOT / "docs_for_ai" / "wcs_base_hbm_migration_ledger.csv"

ENTITY_ANNOTATION = "@Entity"


@dataclass
class ColumnInfo:
    field_name: str
    column_name: str
    java_type: str
    nullable: bool | None = None
    length: str | None = None
    precision: str | None = None
    scale: str | None = None
    temporal: str | None = None
    lob: bool = False
    id_field: bool = False


@dataclass
class MappingInfo:
    source_path: Path
    root_name: str
    old_class_name: str
    class_name: str
    table_name: str
    package_name: str
    entity_package: str
    repository_package: str
    repository_name: str
    entity_path: Path
    repository_path: Path
    id_class_name: str | None
    id_class_path: Path | None
    id_type: str
    id_fields: list[ColumnInfo] = field(default_factory=list)
    fields: list[ColumnInfo] = field(default_factory=list)
    repository_exists: bool = False
    entity_exists: bool = False
    id_class_exists: bool = False


def clean_text(text: str) -> str:
    text = re.sub(r"<\?xml[^>]*\?>", "", text, flags=re.I)
    text = re.sub(r"<!DOCTYPE[^>]*>", "", text, flags=re.I)
    text = re.sub(r"<!--.*?-->", "", text, flags=re.S)
    return text


def parse_attrs(text: str) -> dict[str, str]:
    return {match.group(1): match.group(2) for match in re.finditer(r'([:\w-]+)\s*=\s*"([^"]*)"', text)}


def normalize_identifier(name: str) -> str:
    value = re.sub(r"[^0-9A-Za-z_]", "", name or "")
    if not value:
        return "value"
    if value[0].isdigit():
        value = f"field{value}"
    if keyword.iskeyword(value):
        value = f"{value}Value"
    return value


def normalize_package_segment(name: str) -> str:
    value = re.sub(r"[^0-9a-zA-Z]", "", name).lower()
    if not value:
        value = "legacy"
    if value[0].isdigit():
        value = f"p{value}"
    if keyword.iskeyword(value):
        value = f"{value}pkg"
    return value


def upper_first(name: str) -> str:
    return name[:1].upper() + name[1:] if name else name


def java_type_for_hbm(type_name: str | None) -> tuple[str, str | None, bool]:
    type_name = (type_name or "string").strip()
    lowered = type_name.lower()
    mapping = {
        "string": ("String", None, False),
        "java.lang.string": ("String", None, False),
        "integer": ("Integer", None, False),
        "int": ("Integer", None, False),
        "java.lang.integer": ("Integer", None, False),
        "long": ("Long", None, False),
        "java.lang.long": ("Long", None, False),
        "short": ("Short", None, False),
        "java.lang.short": ("Short", None, False),
        "double": ("Double", None, False),
        "java.lang.double": ("Double", None, False),
        "float": ("Float", None, False),
        "java.lang.float": ("Float", None, False),
        "java.math.bigdecimal": ("BigDecimal", None, False),
        "big_decimal": ("BigDecimal", None, False),
        "java.util.date": ("Date", "TIMESTAMP", False),
        "java.sql.timestamp": ("Date", "TIMESTAMP", False),
        "timestamp": ("Date", "TIMESTAMP", False),
        "java.sql.date": ("Date", "DATE", False),
        "date": ("Date", "DATE", False),
        "blob": ("byte[]", None, True),
        "org.springframework.orm.hibernate3.support.clobstringtype": ("String", None, True),
    }
    return mapping.get(lowered, ("String", None, False))


def parse_column_attrs(body: str) -> dict[str, str]:
    column_match = re.search(r"<column\b([^>]*)/?>(?:\s*</column>)?", body, flags=re.S)
    if not column_match:
        return {}
    return parse_attrs(column_match.group(1))


def column_info_from_tag(
    attrs: dict[str, str],
    body: str,
    referenced_id_types: dict[str, str],
    default_field_name: str | None = None,
    force_id: bool = False,
) -> ColumnInfo | None:
    nested_attrs = parse_column_attrs(body)
    field_name = normalize_identifier(attrs.get("name") or default_field_name or "")
    column_name = attrs.get("column") or nested_attrs.get("name")
    if not column_name and force_id and attrs.get("name"):
        column_name = attrs["name"]
    if not field_name or not column_name:
        return None

    if "class" in attrs:
        java_type = referenced_id_types.get(attrs["class"], "String")
        temporal = None
        lob = False
    else:
        java_type, temporal, lob = java_type_for_hbm(attrs.get("type"))

    nullable_raw = nested_attrs.get("not-null") or attrs.get("not-null")
    nullable = None if nullable_raw is None else nullable_raw.lower() != "true"
    length = nested_attrs.get("length") or attrs.get("length")
    precision = nested_attrs.get("precision") or attrs.get("precision")
    scale = nested_attrs.get("scale") or attrs.get("scale")

    return ColumnInfo(
        field_name=field_name,
        column_name=column_name,
        java_type=java_type,
        nullable=nullable,
        length=length,
        precision=precision,
        scale=scale,
        temporal=temporal,
        lob=lob,
        id_field=force_id,
    )


def find_elements(text: str, tag: str) -> list[tuple[dict[str, str], str]]:
    results: list[tuple[dict[str, str], str, int]] = []

    open_close = re.compile(rf"<{tag}\b([^>]*)>(.*?)</{tag}>", re.S)
    self_closing = re.compile(rf"<{tag}\b([^>]*)/>", re.S)

    for match in open_close.finditer(text):
        results.append((parse_attrs(match.group(1)), match.group(2), match.start()))
    for match in self_closing.finditer(text):
        results.append((parse_attrs(match.group(1)), "", match.start()))

    results.sort(key=lambda item: item[2])
    return [(attrs, body) for attrs, body, _ in results]


def derive_package(source_path: Path, old_class_name: str, existing_package: str | None) -> tuple[str, str, str]:
    if existing_package:
        entity_package = existing_package
        if existing_package.endswith(".entity") or existing_package.endswith(".repository"):
            repository_package = existing_package.rsplit(".", 1)[0]
            entity_package = existing_package.rsplit(".", 1)[0]
        else:
            repository_package = existing_package
        return existing_package, entity_package, repository_package

    if source_path.is_relative_to(HBM_ROOTS[0]):
        domain_parts = ["legacyframe"]
    elif source_path.is_relative_to(HBM_ROOTS[1]):
        domain_parts = ["legacycc"]
    elif source_path.is_relative_to(HBM_ROOTS[3]):
        domain_parts = ["legacycss"]
    else:
        relative_parent = source_path.relative_to(HBM_ROOTS[2]).parent
        domain_parts = [normalize_package_segment(part) for part in relative_parent.parts if part]
        if not domain_parts:
            domain_parts = ["legacynet"]

    package_name = f"{TARGET_PACKAGE_ROOT}." + ".".join(domain_parts)
    entity_package = package_name
    repository_package = package_name
    return package_name, entity_package, repository_package


def package_to_path(package_name: str) -> Path:
    return TARGET_ROOT / Path(*package_name.split("."))


def collect_existing_sources() -> tuple[dict[str, tuple[str, Path]], dict[str, tuple[str, Path]]]:
    existing_entities: dict[str, tuple[str, Path]] = {}
    existing_repositories: dict[str, tuple[str, Path]] = {}
    base = TARGET_ROOT / "com" / "worldline" / "wcs" / "base" / "jpa"
    for java_file in base.rglob("*.java"):
        content = java_file.read_text(encoding="utf-8")
        package_match = re.search(r"package\s+([a-zA-Z0-9_.]+);", content)
        if not package_match:
            continue
        package_name = package_match.group(1)
        class_match = re.search(r"public\s+(?:class|interface)\s+([A-Za-z0-9_]+)", content)
        if not class_match:
            continue
        simple_name = class_match.group(1)
        if ENTITY_ANNOTATION in content:
            existing_entities[simple_name] = (package_name, java_file)
        elif "JpaRepository" in content and simple_name.endswith("Repository"):
            existing_repositories[simple_name] = (package_name, java_file)
    return existing_entities, existing_repositories


def collect_primary_key_types() -> dict[str, str]:
    key_types: dict[str, str] = {}
    mappings_raw: dict[str, tuple[str, str]] = {}
    for root in HBM_ROOTS:
        for mapping_file in root.rglob("*.hbm.xml"):
            text = clean_text(mapping_file.read_text(encoding="utf-8", errors="ignore"))
            class_match = re.search(r"<class\b([^>]*)>(.*)</class>", text, re.S)
            if not class_match:
                continue
            attrs = parse_attrs(class_match.group(1))
            body = class_match.group(2)
            old_class_name = attrs["name"]
            class_name = old_class_name.split(".")[-1]

            composite = re.search(r"<composite-id\b([^>]*)>(.*?)</composite-id>", body, re.S)
            if composite:
                key_types[old_class_name] = f"{class_name}Id"
                continue

            single_id = re.search(r"<id\b([^>]*)>(.*?)</id>", body, re.S)
            if not single_id:
                single_id = re.search(r"<id\b([^>]*)/>", body, re.S)
                single_id_body = ""
            else:
                single_id_body = single_id.group(2)
            if single_id:
                id_attrs = parse_attrs(single_id.group(1))
                id_type, _, _ = java_type_for_hbm(id_attrs.get("type"))
                key_types[old_class_name] = id_type
                continue

            mappings_raw[old_class_name] = (class_name, mapping_file.name)

    return key_types


def parse_mappings() -> list[MappingInfo]:
    existing_entities, existing_repositories = collect_existing_sources()
    referenced_id_types = collect_primary_key_types()
    mappings: list[MappingInfo] = []

    for root in HBM_ROOTS:
        root_name = root.name
        for mapping_file in sorted(root.rglob("*.hbm.xml")):
            text = clean_text(mapping_file.read_text(encoding="utf-8", errors="ignore"))
            class_match = re.search(r"<class\b([^>]*)>(.*)</class>", text, re.S)
            if not class_match:
                continue

            class_attrs = parse_attrs(class_match.group(1))
            class_body = class_match.group(2)
            old_class_name = class_attrs["name"]
            class_name = old_class_name.split(".")[-1]
            existing_entity = existing_entities.get(class_name)
            package_name, entity_package, repository_package = derive_package(mapping_file, old_class_name, existing_entity[0] if existing_entity else None)

            entity_path = package_to_path(entity_package) / f"{class_name}.java"
            repository_name = f"{class_name}Repository"
            existing_repository = existing_repositories.get(repository_name)
            if existing_repository:
                repository_package = existing_repository[0]
                repository_path = existing_repository[1]
            else:
                repository_path = package_to_path(repository_package) / f"{repository_name}.java"

            id_fields: list[ColumnInfo] = []
            fields_by_name: OrderedDict[str, ColumnInfo] = OrderedDict()
            id_class_name: str | None = None
            id_type = "String"

            composite = re.search(r"<composite-id\b([^>]*)>(.*?)</composite-id>", class_body, re.S)
            if composite:
                id_class_name = f"{class_name}Id"
                id_type = id_class_name
                composite_body = composite.group(2)
                for attrs, body in find_elements(composite_body, "key-property"):
                    info = column_info_from_tag(attrs, body, referenced_id_types, force_id=True)
                    if info:
                        id_fields.append(info)
                        fields_by_name[info.field_name] = info
                for attrs, body in find_elements(composite_body, "key-many-to-one"):
                    info = column_info_from_tag(attrs, body, referenced_id_types, force_id=True)
                    if info:
                        id_fields.append(info)
                        fields_by_name[info.field_name] = info
            else:
                id_match = re.search(r"<id\b([^>]*)>(.*?)</id>", class_body, re.S)
                id_body = ""
                if not id_match:
                    id_match = re.search(r"<id\b([^>]*)/>", class_body, re.S)
                else:
                    id_body = id_match.group(2)
                if id_match:
                    info = column_info_from_tag(parse_attrs(id_match.group(1)), id_body, referenced_id_types, force_id=True)
                    if info:
                        id_type = info.java_type
                        id_fields.append(info)
                        fields_by_name[info.field_name] = info

            for attrs, body in find_elements(class_body, "property"):
                info = column_info_from_tag(attrs, body, referenced_id_types)
                if info and info.field_name not in fields_by_name:
                    fields_by_name[info.field_name] = info

            id_class_path = package_to_path(entity_package) / f"{id_class_name}.java" if id_class_name else None
            mapping = MappingInfo(
                source_path=mapping_file,
                root_name=root_name,
                old_class_name=old_class_name,
                class_name=class_name,
                table_name=class_attrs["table"],
                package_name=package_name,
                entity_package=entity_package,
                repository_package=repository_package,
                repository_name=repository_name,
                entity_path=entity_path,
                repository_path=repository_path,
                id_class_name=id_class_name,
                id_class_path=id_class_path,
                id_type=id_type,
                id_fields=id_fields,
                fields=list(fields_by_name.values()),
                repository_exists=existing_repository is not None,
                entity_exists=existing_entity is not None,
                id_class_exists=id_class_path.exists() if id_class_path else False,
            )
            mappings.append(mapping)

    return mappings


def render_column_annotation(info: ColumnInfo) -> str:
    parts = [f'name = "{info.column_name}"']
    if info.nullable is not None:
        parts.append(f"nullable = {'true' if info.nullable else 'false'}")
    if info.length and info.java_type == "String":
        parts.append(f"length = {info.length}")
    effective_precision = info.precision
    if info.java_type == "BigDecimal" and info.scale and not effective_precision:
        effective_precision = "38"
    if effective_precision and info.java_type == "BigDecimal":
        parts.append(f"precision = {effective_precision}")
    if info.scale and info.java_type == "BigDecimal":
        parts.append(f"scale = {info.scale}")
    return "@Column(" + ", ".join(parts) + ")"


def render_entity(mapping: MappingInfo) -> str:
    imports = {"jakarta.persistence.Column", "jakarta.persistence.Entity", "jakarta.persistence.Table"}
    if mapping.id_class_name:
        imports.add("jakarta.persistence.Id")
        imports.add("jakarta.persistence.IdClass")
    else:
        imports.add("jakarta.persistence.Id")

    if any(field.temporal for field in mapping.fields):
        imports.add("jakarta.persistence.Temporal")
        imports.add("jakarta.persistence.TemporalType")
        imports.add("java.util.Date")
    if any(field.lob for field in mapping.fields):
        imports.add("jakarta.persistence.Lob")
    if any(field.java_type == "BigDecimal" for field in mapping.fields):
        imports.add("java.math.BigDecimal")

    field_lines: list[str] = []
    for field in mapping.fields:
        if field.id_field:
            field_lines.append("    @Id")
        if field.temporal:
            field_lines.append(f"    @Temporal(TemporalType.{field.temporal})")
        if field.lob:
            field_lines.append("    @Lob")
        field_lines.append(f"    {render_column_annotation(field)}")
        field_lines.append(f"    private {field.java_type} {field.field_name};")
        field_lines.append("")

    accessor_lines: list[str] = []
    for field in mapping.fields:
        suffix = upper_first(field.field_name)
        accessor_lines.append(f"    public {field.java_type} get{suffix}() {{")
        accessor_lines.append(f"        return {field.field_name};")
        accessor_lines.append("    }")
        accessor_lines.append("")
        accessor_lines.append(f"    public void set{suffix}({field.java_type} {field.field_name}) {{")
        accessor_lines.append(f"        this.{field.field_name} = {field.field_name};")
        accessor_lines.append("    }")
        accessor_lines.append("")

    id_class_line = f"@IdClass({mapping.id_class_name}.class)\n" if mapping.id_class_name else ""
    return (
        f"package {mapping.entity_package};\n\n"
        + "".join(f"import {item};\n" for item in sorted(imports))
        + "\n"
        + "@Entity\n"
        + id_class_line
        + f'@Table(name = "{mapping.table_name}")\n'
        + f"public class {mapping.class_name} {{\n\n"
        + "\n".join(field_lines).rstrip()
        + "\n\n"
        + "\n".join(accessor_lines).rstrip()
        + "\n}\n"
    )


def render_id_class(mapping: MappingInfo) -> str:
    assert mapping.id_class_name is not None
    imports = {"java.io.Serializable", "java.util.Objects"}
    if any(field.java_type == "BigDecimal" for field in mapping.id_fields):
        imports.add("java.math.BigDecimal")
    if any(field.temporal for field in mapping.id_fields):
        imports.add("java.util.Date")

    field_lines: list[str] = []
    accessor_lines: list[str] = []
    equals_parts = []
    hash_parts = []
    for field in mapping.id_fields:
        field_lines.append(f"    private {field.java_type} {field.field_name};")
        suffix = upper_first(field.field_name)
        accessor_lines.append("")
        accessor_lines.append(f"    public {field.java_type} get{suffix}() {{")
        accessor_lines.append(f"        return {field.field_name};")
        accessor_lines.append("    }")
        accessor_lines.append("")
        accessor_lines.append(f"    public void set{suffix}({field.java_type} {field.field_name}) {{")
        accessor_lines.append(f"        this.{field.field_name} = {field.field_name};")
        accessor_lines.append("    }")
        equals_parts.append(f"Objects.equals({field.field_name}, that.{field.field_name})")
        hash_parts.append(field.field_name)

    return (
        f"package {mapping.entity_package};\n\n"
        + "".join(f"import {item};\n" for item in sorted(imports))
        + "\n"
        + f"public class {mapping.id_class_name} implements Serializable {{\n\n"
        + "\n".join(field_lines)
        + "\n\n"
        + f"    public {mapping.id_class_name}() {{\n"
        + "    }\n"
        + "".join(accessor_lines)
        + "\n\n"
        + "    @Override\n"
        + "    public boolean equals(Object o) {\n"
        + "        if (this == o) {\n"
        + "            return true;\n"
        + "        }\n"
        + f"        if (!(o instanceof {mapping.id_class_name} that)) {{\n"
        + "            return false;\n"
        + "        }\n"
        + f"        return {' && '.join(equals_parts) if equals_parts else 'true'};\n"
        + "    }\n\n"
        + "    @Override\n"
        + "    public int hashCode() {\n"
        + f"        return Objects.hash({', '.join(hash_parts)});\n"
        + "    }\n"
        + "}\n"
    )


def render_repository(mapping: MappingInfo) -> str:
    entity_import = f"{mapping.entity_package}.{mapping.class_name}"
    imports = [
        entity_import,
        "org.springframework.data.jpa.repository.JpaRepository",
        "org.springframework.data.jpa.repository.JpaSpecificationExecutor",
    ]
    if "." in mapping.id_type and mapping.id_type not in {"String", "Integer", "Long", "Short", "Double", "Float", "BigDecimal", "Date", "byte[]"}:
        imports.insert(1, f"{mapping.entity_package}.{mapping.id_type}")

    return (
        f"package {mapping.repository_package};\n\n"
        + "".join(f"import {item};\n" for item in imports)
        + "\n"
        + f"public interface {mapping.repository_name} extends JpaRepository<{mapping.class_name}, {mapping.id_type}>, "
        + f"JpaSpecificationExecutor<{mapping.class_name}> {{\n"
        + "}\n"
    )


def update_existing_repository(repository_path: Path) -> bool:
    content = repository_path.read_text(encoding="utf-8")
    if "JpaSpecificationExecutor" in content:
        return False
    entity_match = re.search(r"extends\s+JpaRepository<\s*([A-Za-z0-9_]+)\s*,", content)
    if not entity_match:
        return False
    entity_name = entity_match.group(1)
    updated = content
    if "import org.springframework.data.jpa.repository.JpaSpecificationExecutor;" not in updated:
        last_import = None
        for import_match in re.finditer(r"^import\s+.*?;$", updated, flags=re.M):
            last_import = import_match
        if last_import:
            insert_pos = last_import.end()
            updated = updated[:insert_pos] + "\nimport org.springframework.data.jpa.repository.JpaSpecificationExecutor;" + updated[insert_pos:]
        else:
            package_match = re.search(r"^package\s+.*?;$", updated, flags=re.M)
            insert_pos = package_match.end() if package_match else 0
            updated = updated[:insert_pos] + "\n\nimport org.springframework.data.jpa.repository.JpaSpecificationExecutor;" + updated[insert_pos:]
    updated = re.sub(
        r"(extends\s+JpaRepository<\s*[A-Za-z0-9_]+\s*,\s*[^>]+>)",
        rf"\1, JpaSpecificationExecutor<{entity_name}>",
        updated,
        count=1,
    )
    repository_path.write_text(updated, encoding="utf-8")
    return True


def write_if_missing(path: Path, content: str) -> bool:
    if path.exists():
        return False
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")
    return True


def write_ledger(mappings: list[MappingInfo], stats: dict[str, int]) -> None:
    LEDGER_PATH.parent.mkdir(parents=True, exist_ok=True)
    with LEDGER_PATH.open("w", encoding="utf-8", newline="") as csv_file:
        writer = csv.writer(csv_file)
        writer.writerow(["old_class", "table", "new_entity", "new_repository", "id_type", "status", "source_hbm"])
        for mapping in mappings:
            statuses: list[str] = []
            statuses.append("entity_existing" if mapping.entity_exists else "entity_generated")
            statuses.append("repository_existing" if mapping.repository_exists else "repository_generated")
            if mapping.id_class_name:
                statuses.append("id_existing" if mapping.id_class_exists else "id_generated")
            writer.writerow(
                [
                    mapping.old_class_name,
                    mapping.table_name,
                    f"{mapping.entity_package}.{mapping.class_name}",
                    f"{mapping.repository_package}.{mapping.repository_name}",
                    mapping.id_type,
                    "|".join(statuses),
                    str(mapping.source_path.relative_to(ROOT)),
                ]
            )
        writer.writerow([])
        writer.writerow(["stats", "value"])
        for key, value in stats.items():
            writer.writerow([key, value])


def main() -> None:
    mappings = parse_mappings()
    generated_entities = 0
    generated_id_classes = 0
    generated_repositories = 0
    updated_repositories = 0

    for mapping in mappings:
        if write_if_missing(mapping.entity_path, render_entity(mapping)):
            generated_entities += 1
        if mapping.id_class_name and mapping.id_class_path and write_if_missing(mapping.id_class_path, render_id_class(mapping)):
            generated_id_classes += 1
        if write_if_missing(mapping.repository_path, render_repository(mapping)):
            generated_repositories += 1
        elif update_existing_repository(mapping.repository_path):
            updated_repositories += 1

    stats = {
        "mapping_count": len(mappings),
        "generated_entities": generated_entities,
        "generated_id_classes": generated_id_classes,
        "generated_repositories": generated_repositories,
        "updated_repositories": updated_repositories,
    }
    write_ledger(mappings, stats)

    for key, value in stats.items():
        print(f"{key}={value}")


if __name__ == "__main__":
    main()
