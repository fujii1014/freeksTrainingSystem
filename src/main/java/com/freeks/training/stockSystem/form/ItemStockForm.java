package com.freeks.training.stockSystem.form;

import com.freeks.training.stockSystem.validate.HalfAlphaNumValidate;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ItemStockForm extends BaseForm {

	private int stockId;//在庫ID
	private int itemId;//商品ID
	private int currentStock; // 現在在庫数（画面表示用：通常は入力不可）

	private int inCount; // 入庫数（未入力NG、0以上）

	private int outCount; // 出庫数（未入力NG、0以上）

	@HalfAlphaNumValidate
	private String storageLocation;//保管場所

	private String createUser;//作成者
	private String createDate;//作成日時
	private String updateUser;//更新者
	private String updateDate;//更新日時

	// ★ 追加
	/** 楽観ロック用バージョン */
	private int version;
}
