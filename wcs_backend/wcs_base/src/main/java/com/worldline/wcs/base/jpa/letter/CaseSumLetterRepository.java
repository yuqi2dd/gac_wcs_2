package com.worldline.wcs.base.jpa.letter;

import com.worldline.wcs.base.jpa.letter.CaseSumLetter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseSumLetterRepository extends JpaRepository<CaseSumLetter, String>, JpaSpecificationExecutor<CaseSumLetter> {
}
