package com.example.shop.service;

import com.example.shop.dao.CartDao;
import com.example.shop.dao.ProductDao;
import com.example.shop.exception.ValidationException;
import com.example.shop.model.CartItem;
import com.example.shop.model.Product;

import java.sql.SQLException;
import java.util.List;

/**
 * 购物车业务：加购、改数量、删除、统计。
 *
 * <p>所有数量都会和商品库存做校验，库存不足或商品下架时抛出 ValidationException，
 * 由 Servlet 转成页面提示。</p>
 */
public class CartService {

    private final CartDao cartDao = new CartDao();
    private final ProductDao productDao = new ProductDao();

    public List<CartItem> list(long userId) throws SQLException {
        return cartDao.findByUser(userId);
    }

    public int count(long userId) throws SQLException {
        return cartDao.countQuantity(userId);
    }

    /**
     * 加购：已有则累加数量，并校验不超过库存。
     */
    public void add(long userId, long productId, int quantity) throws SQLException, ValidationException {
        int addQuantity = Math.max(quantity, 1);
        Product product = productDao.findById(productId);
        if (product == null) {
            throw new ValidationException("商品不存在");
        }
        if (product.getStock() <= 0) {
            throw new ValidationException("该商品已售罄");
        }

        CartItem existing = cartDao.findByUserAndProduct(userId, productId);
        int target = (existing == null ? 0 : existing.getQuantity()) + addQuantity;
        if (target > product.getStock()) {
            throw new ValidationException("库存不足，最多可购买 " + product.getStock() + " 件");
        }

        if (existing == null) {
            cartDao.insert(userId, productId, target);
        } else {
            cartDao.updateQuantity(userId, productId, target);
        }
    }

    /**
     * 修改数量：数量 <= 0 视为删除；超过库存则拒绝。
     */
    public void updateQuantity(long userId, long productId, int quantity)
            throws SQLException, ValidationException {
        if (quantity <= 0) {
            cartDao.delete(userId, productId);
            return;
        }
        Product product = productDao.findById(productId);
        if (product == null) {
            throw new ValidationException("商品不存在");
        }
        if (quantity > product.getStock()) {
            throw new ValidationException("库存不足，最多可购买 " + product.getStock() + " 件");
        }
        cartDao.updateQuantity(userId, productId, quantity);
    }

    public void remove(long userId, long productId) throws SQLException {
        cartDao.delete(userId, productId);
    }
}
