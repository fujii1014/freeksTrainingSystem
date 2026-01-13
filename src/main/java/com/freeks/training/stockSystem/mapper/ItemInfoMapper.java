package com.freeks.training.stockSystem.mapper;
//Java から DB（データベース）を操作するための窓口
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.freeks.training.stockSystem.entity.ItemInfoEntity;
import com.freeks.training.stockSystem.entity.ItemStockEntity;

@Repository
@Mapper
public interface ItemInfoMapper {
 public List<ItemInfoEntity> getFindAll();
 
 //商品情報取得
 public ItemInfoEntity findByItemId(int itemId);
 
 //商品情報取得
 public ItemInfoEntity findByItemName(String itemName);

 //在庫情報取得
 public ItemStockEntity findStockByItemId(int itemId);
 
 //商品情報登録
 public int insert(ItemInfoEntity entity);
 
 //在庫情報登録
 public int stockInsert(ItemStockEntity entity);
 
 //商品情報更新
 public int updateItemInfo(ItemInfoEntity entity);
 
 //在庫情報更新
 public int updateStock(ItemStockEntity entity);
 
 //商品情報削除
 public int deleteItemByItemId(int itemId);
 
 //在庫情報削除
 public int deleteStockByItemId(int stockId);
}
 
 
 
 
 
 
 
 
 
 
 
 
 
 
 
 
 
 
 
