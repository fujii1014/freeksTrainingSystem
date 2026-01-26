package com.freeks.training.stockSystem.form;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ItemStockForm extends BaseForm {

	private int stockId;//在庫ID
	private int itemId;//商品ID
	private int currentStock; // 現在在庫数（画面表示用：通常は入力不可）

	@NotNull(message = "入庫数を入力してください")
	@Min(value = 0, message = "入庫数は0以上で入力してください")
	private Integer inCount; // 入庫数（未入力NG、0以上）

	@NotNull(message = "出庫数を入力してください")
	@Min(value = 0, message = "出庫数は0以上で入力してください")
	private Integer outCount; // 出庫数（未入力NG、0以上）

	@NotBlank(message = "保管場所を入力してください")
	private String storageLocation;//保管場所

	private String createUser;//作成者
	private String createDate;//作成日時
	private String updateUser;//更新者
	private String updateDate;//更新日時

	// ★ 追加
	/** 楽観ロック用バージョン */
	private int version;
}
