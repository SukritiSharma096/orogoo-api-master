package com.tuespotsolutions.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.BuyPackageByQrCodeScanner;

@Repository
public interface BuyPackageByQrCodeScannerRepository extends JpaRepository<BuyPackageByQrCodeScanner, Long>{

	public Optional<BuyPackageByQrCodeScanner> findByPackageIdAndUserIdAndUserType(Long packageId, Long userId, String userType);
	public Optional<BuyPackageByQrCodeScanner> findByUserIdAndUserType(Long userId, String userType);
	Boolean existsByPackageIdAndUserIdAndUserType(Long packageId, Long userId, String userType);
	
}
