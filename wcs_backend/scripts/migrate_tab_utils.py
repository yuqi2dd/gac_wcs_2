"""Migrate duplicated private helpers in tabpage/*TabService to wcs_base util classes."""

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "wcs_web/src/main/java/com/worldline/wcs/web/tabpage"

ERROR_CODES = {
    "InfoRepairTabService.java": "VALIDATION_ERROR",
    "RepossHandleInfoTabService.java": "REPOSS_HANDLE_BAD_REQUEST",
    "DdPaymentTabService.java": "DD_PAYMENT_BAD_REQUEST",
    "FeeWaiveoffTabService.java": "FEE_WAIVEOFF_BAD_REQUEST",
    "CaseFlagTabService.java": "CASE_FLAG_BAD_REQUEST",
    "WriteoffRepaymentTabService.java": "WRITEOFF_REPAYMENT_BAD_REQUEST",
    "CollectionHistoryTabService.java": "COLLECTION_HISTORY_BAD_REQUEST",
    "OutsourcingInfoTabService.java": "OUTSOURCING_INFO_BAD_REQUEST",
    "CaseInfoTabService.java": "CASE_INFO_BAD_REQUEST",
    "CfvInfoTabService.java": "CFV_INFO_BAD_REQUEST",
    "ApproveProgressTabService.java": "APPROVE_PROGRESS_BAD_REQUEST",
    "ViewLitigationInfoTabService.java": "VIEW_LITIGATION_INFO_BAD_REQUEST",
    "RepaymentPlanTabService.java": "REPAYMENT_PLAN_BAD_REQUEST",
    "CarInfoTabService.java": "CAR_INFO_BAD_REQUEST",
    "CmsHistoryTabService.java": "CMS_HISTORY_BAD_REQUEST",
}

COMMON_METHODS_TO_REMOVE = [
    "requireText(String value, String message)",
    "blankToNull(String value)",
    "trimToNull(String value)",
    "firstNonBlank(String... values)",
    "firstNonBlank(String first, String second)",
    "newId()",
    "stringValue(Object value)",
    "stringValue(Object primary, Object fallback)",
    "asString(Object value)",
]

# Only remove date helpers that match WcsDates standard yyyy-MM-dd HH:mm:ss semantics.
EXTRA_METHODS_TO_REMOVE = {
    "InfoRepairTabService.java": ["formatDate(Date value)"],
    "CarInfoTabService.java": ["formatDateTime(Date date)"],
    "FeeWaiveoffTabService.java": ["formatDateTime(Date value)"],
    "ApproveProgressTabService.java": ["formatDateTime(Object value)"],
    "CmsHistoryTabService.java": ["formatDateTime(Object value)"],
}

CALL_REPLACEMENTS = [
    (r"(?<![\w.])requireText\(", "WcsValidation.requireText("),
    (r"(?<![\w.])blankToNull\(", "WcsStrings.blankToNull("),
    (r"(?<![\w.])trimToNull\(", "WcsStrings.blankToNull("),
    (r"(?<![\w.])firstNonBlank\(", "WcsStrings.firstNonBlank("),
    (r"(?<![\w.])stringValue\(", "WcsStrings.asString("),
    (r"(?<![\w.])asString\(", "WcsStrings.asString("),
    (r"(?<![\w.])newId\(\)", "WcsIds.newUuidHex()"),
]

DATE_CALL_REPLACEMENTS = {
    "InfoRepairTabService.java": [(r"(?<![\w.])formatDate\(", "WcsDates.formatDateTime(")],
    "CarInfoTabService.java": [(r"(?<![\w.])formatDateTime\(", "WcsDates.formatDateTime(")],
    "FeeWaiveoffTabService.java": [(r"(?<![\w.])formatDateTime\(", "WcsDates.formatDateTime(")],
    "ApproveProgressTabService.java": [(r"(?<![\w.])formatDateTime\(", "WcsDates.formatObject(")],
    "CmsHistoryTabService.java": [(r"(?<![\w.])formatDateTime\(", "WcsDates.formatObject(")],
}

IMPORTS = [
    "import com.worldline.wcs.base.util.WcsDates;",
    "import com.worldline.wcs.base.util.WcsIds;",
    "import com.worldline.wcs.base.util.WcsStrings;",
    "import com.worldline.wcs.base.util.WcsValidation;",
]

STATIC_FORMAT_REMOVALS = [
    r"\n    private static final SimpleDateFormat DATE_TIME_FORMAT =[^\n]+\n",
    r"\n    private static final String DATE_TIME_PATTERN = \"yyyy-MM-dd HH:mm:ss\";\n",
]


def remove_method_block(text: str, signature: str) -> str:
    pattern = rf"\n    private String {re.escape(signature)} \{{"
    while True:
        match = re.search(pattern, text)
        if not match:
            break
        start = match.start()
        brace_index = match.end() - 1
        depth = 0
        end_index = None
        for index in range(brace_index, len(text)):
            char = text[index]
            if char == "{":
                depth += 1
            elif char == "}":
                depth -= 1
                if depth == 0:
                    end_index = index + 1
                    break
        if end_index is None:
            break
        text = text[:start] + text[end_index:]
    return text


def add_imports(text: str, needed: set[str]) -> str:
    for imp in IMPORTS:
        if imp in needed and imp not in text:
            marker = "\nimport com.worldline.wcs.base.model.WcsException;"
            if marker in text:
                text = text.replace(marker, marker + "\n" + imp, 1)
            else:
                first_import = text.find("\nimport ")
                if first_import != -1:
                    text = text[:first_import] + "\n" + imp + text[first_import:]
    return text


def dedupe_util_imports(text: str) -> str:
    lines = text.splitlines()
    seen = set()
    result = []
    for line in lines:
        if line.startswith("import com.worldline.wcs.base.util."):
            if line in seen:
                continue
            seen.add(line)
        result.append(line)
    return "\n".join(result) + ("\n" if text.endswith("\n") else "")


def needed_imports(text: str) -> set[str]:
    needed = set()
    if "WcsValidation." in text:
        needed.add("import com.worldline.wcs.base.util.WcsValidation;")
    if "WcsStrings." in text:
        needed.add("import com.worldline.wcs.base.util.WcsStrings;")
    if "WcsIds." in text:
        needed.add("import com.worldline.wcs.base.util.WcsIds;")
    if "WcsDates." in text:
        needed.add("import com.worldline.wcs.base.util.WcsDates;")
    return needed


for path in sorted(ROOT.rglob("*TabService.java")):
    name = path.name
    if name not in ERROR_CODES:
        continue

    code = ERROR_CODES[name]
    text = path.read_text(encoding="utf-8")
    original = text

    methods = list(COMMON_METHODS_TO_REMOVE)
    methods.extend(EXTRA_METHODS_TO_REMOVE.get(name, []))
    for signature in methods:
        text = remove_method_block(text, signature)

    for pattern in STATIC_FORMAT_REMOVALS:
        if name in {"InfoRepairTabService.java", "CarInfoTabService.java", "ApproveProgressTabService.java"}:
            text = re.sub(pattern, "\n", text)

    for pattern, replacement in CALL_REPLACEMENTS:
        text = re.sub(pattern, replacement, text)

    text = re.sub(
        rf"WcsValidation\.requireText\(([^,\n]+),\s*",
        rf'WcsValidation.requireText(\1, "{code}", ',
        text,
    )

    for pattern, replacement in DATE_CALL_REPLACEMENTS.get(name, []):
        text = re.sub(pattern, replacement, text)

    text = re.sub(r"this::blankToNull\b", "WcsStrings::blankToNull", text)
    text = re.sub(r"this::trimToNull\b", "WcsStrings::blankToNull", text)

    text = add_imports(text, needed_imports(text))
    text = dedupe_util_imports(text)

    if text != original:
        path.write_text(text, encoding="utf-8")
        print(f"migrated: {name}")
    else:
        print(f"unchanged: {name}")
