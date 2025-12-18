package lk.webpoint.service;

import lk.webpoint.dto.shopDTO;
import lk.webpoint.entity.Shop;
import lk.webpoint.repo.ShopRepo;
import lk.webpoint.util.ApiClient;

import java.util.List;

public class ShopService {

    private final ShopRepo shopRepo;
    public ShopService() {
        this.shopRepo = new ShopRepo();
    }

    public boolean saveShop(shopDTO dto) {
        try {
            // Convert shopDTO to Shop entity
            Shop shop = new Shop(
                    dto.getId(),
                    dto.getShopname(),
                    dto.getOwner(),
                    dto.getAddress(),
                    dto.getPhone1(),
                    dto.getPhone2(),
                    dto.getOpentime(),
                    dto.getClosetime(),
                    dto.getVerifycode()
            );

            return shopRepo.saveShop(shop);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isShopExists() {
        try {
            List<shopDTO> shops = ApiClient.getAllShops();
            return shops != null && !shops.isEmpty();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public shopDTO getShop() {
        try {
            List<shopDTO> shops = ApiClient.getAllShops();
            if (shops != null && !shops.isEmpty()) {
                return shops.get(0);
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public shopDTO getShopById(String id) {
        try {
            return ApiClient.getShopById(id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean validateShopData(shopDTO dto) {
        if (dto == null) {
            return false;
        }
        if (dto.getShopname() == null || dto.getShopname().trim().isEmpty()) {
            return false;
        }
        if (dto.getOwner() == null || dto.getOwner().trim().isEmpty()) {
            return false;
        }
        if (dto.getPhone1() == null || dto.getPhone1().trim().isEmpty()) {
            return false;
        }
        if (dto.getVerifycode() == null || dto.getVerifycode().trim().isEmpty()) {
            return false;
        }
        return true;
    }

    public boolean verifyShopAgainstDatabase(shopDTO inputShop, shopDTO dbShop) {
        if (dbShop == null) {
            return false;
        }

        // Handle null values in comparison
        return (inputShop.getShopname() != null && inputShop.getShopname().equals(dbShop.getShopname())) &&
                (inputShop.getOwner() != null && inputShop.getOwner().equals(dbShop.getOwner())) &&
                (inputShop.getAddress() != null && inputShop.getAddress().equals(dbShop.getAddress())) &&
                (inputShop.getPhone1() != null && inputShop.getPhone1().equals(dbShop.getPhone1())) &&
                (inputShop.getVerifycode() != null && inputShop.getVerifycode().equals(dbShop.getVerifycode()));
    }
}