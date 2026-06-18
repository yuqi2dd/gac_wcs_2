package com.worldline.wcs.base.jpa.dealer;

import com.worldline.wcs.base.jpa.dealer.Dealer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DealerRepository extends JpaRepository<Dealer, String>, JpaSpecificationExecutor<Dealer> {
}
