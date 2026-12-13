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
 * <p>所有数量都会和商品库存做校验，库存不足或商品不存在时抛出 ValidationException，
 * 由 Servlet 转成页面提示。</p>
 */
public class CartService {

    private final CartDao cartDao = new CartDao();
    private final ProductDao productDao = new ProductDao();

    /**
     * 查询某用户的购物车列表。
     */
    public List<CartItem> list(long userId) throws SQLException {
        return cartDao.findByUser(userId);
    }

    /**
     * 统计购物车商品总件数，用于导航栏角标。
     */
    public int count(long userId) throws SQLException {
        return cartDao.countQuantity(userId);
    }

    /**
     * 加购：已有记录则累加数量，并校验不超过库存。
     *
     * @param quantity 本次加入的数量，小于 1 时按 1 处理
     * @throws ValidationException 商品不存在、已售罄或超出库存
     */
    public void add(long userId, long productId, int quantity) throws SQLException, ValidationException {
        int addQuantity = Math.max(quantity, 1);

        // 1. 商品必须存在且还有库存
        Product product = productDao.findById(productId);
        if (product == null) {
            throw new ValidationException("商品不存在");
        }
        if (product.getStock() <= 0) {
            throw new ValidationException("该商品已售罄");
        }

        // 2. 计算累加后的数量：购物车已有数量 + 本次数量
        CartItem existing = cartDao.findByUserAndProduct(userId, productId);
        int target = (existing == null ? 0 : existing.getQuantity()) + addQuantity;

        // 3. 不能超过库存
        if (target > product.getStock()) {
            throw new ValidationException("库存不足，最多可购买 " + product.getStock() + " 件");
        }

        // 4. 不存在则插入，存在则更新
        if (existing == null) {
            cartDao.insert(userId, productId, target);
        } else {
            cartDao.updateQuantity(userId, productId, target);
        }
    }

    /**
     * 修改数量：数量小于等于 0 视为删除，否则校验库存后更新。
     *
     * @throws ValidationException 商品不存在或超出库存
     */
    public void updateQuantity(long userId, long productId, int quantity)
            throws SQLException, ValidationException {
        // 数量 <= 0 等价于删除，直接返回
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

    /**
     * 从购物车删除某个商品（不做存在性校验，删不到也不报错）。
     */
    public void remove(long userId, long productId) throws SQLException {
        cartDao.delete(userId, productId);
    }
}
