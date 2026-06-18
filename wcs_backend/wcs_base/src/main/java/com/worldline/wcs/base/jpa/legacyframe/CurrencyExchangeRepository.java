package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.CurrencyExchange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CurrencyExchangeRepository extends JpaRepository<CurrencyExchange, String>, JpaSpecificationExecutor<CurrencyExchange> {
}
