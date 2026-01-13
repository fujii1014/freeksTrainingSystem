package com.freeks.training.stockSystem.entity;

import java.util.Date;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ItemStockEntity {
	private int storageStockId;// 在庫ID
	
	private int itemId; // 商品ID
	
	private int stockQuantity; // 在庫数
	
	private int receiveQuantity;// 入庫数量（仕入れなどで増えた数）
	
	private int dispatchQuantity;// 出庫数量（販売などで減った数）s
	
	private String storageLocation;//保管場所
	
	private String createUser;//作成者
	
	private Date createDate;//作成日時
	
	private String updateUser;//更新者
	
	private Date updateDate;//更新日時

	/** 
	 * 論理削除フラグ  
	 * 物理削除は行わず、削除時は true に設定する 
	 */
	private boolean logicalDeleteFlg;
	/** 
	 * 楽観ロック制御用バージョン  
	 * 更新時の排他制御に使用する 
	 */
	private int version;
}
