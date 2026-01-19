package com.freeks.training.stockSystem.form;

import jakarta.validation.constraints.NotBlank;

import com.freeks.training.stockSystem.validate.CommonValidate;
import com.freeks.training.stockSystem.validate.HalfAlphaNumValidate;
import com.freeks.training.stockSystem.validate.NumberValidate;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ItemInfoForm extends BaseForm {

	private int itemId;//商品ID

	//「未入力・空白だけはNG。そのとき表示するエラーメッセージは messages.properties から取る」
	@NotBlank(message = "{Valid.FailInputValue}")
	@CommonValidate
	private String itemName;//商品名称

	@NotBlank(message = "{Valid.FailInputValue}")
	@CommonValidate
	private String itemKubun;//区分
	
	private String kubunName;

	@CommonValidate
	private String maker;//メーカー名
	
	@HalfAlphaNumValidate
	private String jancd;//JANコード

	@NotBlank(message = "{Valid.FailInputValue}")
	@NumberValidate
	private String purchaseUnitPrice;//購入単価

	@NotBlank(message = "{Valid.FailInputValue}")
	@NumberValidate
	private String salesUnitPrice;//販売単価

	@CommonValidate
	private String storageLocation;//保管場所
	private String receiptDate;//入庫日
	private String createUser;//作成者
	private String createDate;//作成日時
	private String updateUser;//更新者
	private String updateDate;//更新日時
}
