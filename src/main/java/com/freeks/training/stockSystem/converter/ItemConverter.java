package com.freeks.training.stockSystem.converter;

// Form と Entity を相互変換する専門クラス
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.freeks.training.stockSystem.entity.ItemInfoEntity;
import com.freeks.training.stockSystem.entity.ItemStockEntity;
import com.freeks.training.stockSystem.form.ItemInfoForm;
import com.freeks.training.stockSystem.form.ItemStockForm;
import com.freeks.training.stockSystem.util.CommonUtil;

@Component
public class ItemConverter {

	@Autowired
	private CommonUtil commonUtil;

	/**
	 * 商品一覧表示用
	 * Entity の List → Form の List
	 */
	public List<ItemInfoForm> entityListToFormList(List<ItemInfoEntity> entityList) {

		List<ItemInfoForm> formList = new ArrayList<>();

		if (entityList == null || entityList.isEmpty()) {
			return formList;
		}

		for (ItemInfoEntity entity : entityList) {
			ItemInfoForm form = entityToForm(entity);
			formList.add(form);
		}

		return formList;
	}

	/**
	 * 商品情報表示用
	 * Entity → Form
	 */
	public ItemInfoForm entityToForm(ItemInfoEntity entity) {

		ItemInfoForm form = new ItemInfoForm();

		form.setItemId(entity.getItemId());
		form.setItemName(entity.getItemName());
		form.setItemKubun(entity.getItemKubun());
		form.setKubunName(entity.getKubunName());
		form.setMaker(entity.getMaker());
		form.setJancd(entity.getJancd());
		form.setPurchaseUnitPrice(String.valueOf(entity.getPurchaseUnitPrice()));
		form.setSalesUnitPrice(String.valueOf(entity.getSalesUnitPrice()));
		form.setStorageLocation(entity.getStorageLocation());

		// 日付は null ガード必須
		if (entity.getReceiptDate() != null) {
			form.setReceiptDate(commonUtil.convertDateToStrDate(entity.getReceiptDate()));
		}
		if (entity.getCreateDate() != null) {
			form.setCreateDate(commonUtil.convertDateToStrDate(entity.getCreateDate()));
		}
		if (entity.getUpdateDate() != null) {
			form.setUpdateDate(commonUtil.convertDateToStrDate(entity.getUpdateDate()));
		}

		form.setCreateUser(entity.getCreateUser());
		form.setUpdateUser(entity.getUpdateUser());

		return form;
	}

	/**
	 * 商品情報登録用
	 * Form → Entity
	 */
	public ItemInfoEntity insertFormToEntity(ItemInfoForm form, String loginUser) {

		ItemInfoEntity entity = new ItemInfoEntity();

		entity.setItemName(form.getItemName());
		entity.setItemKubun(form.getItemKubun());
		entity.setMaker(form.getMaker());
		entity.setJancd(form.getJancd());
		entity.setPurchaseUnitPrice(Integer.parseInt(form.getPurchaseUnitPrice()));
		entity.setSalesUnitPrice(Integer.parseInt(form.getSalesUnitPrice()));
		entity.setStorageLocation(form.getStorageLocation());

		entity.setReceiptDate(commonUtil.nowDate());
		// 共通項目
		entity.setCreateUser(loginUser);
		entity.setCreateDate(commonUtil.nowDate());
		entity.setUpdateUser(loginUser);
		entity.setUpdateDate(commonUtil.nowDate());
		entity.setLogicalDeleteFlg(false);

		return entity;
	}

	/**
	 * 在庫更新用
	 * Form → Entity
	 */
	public ItemStockEntity formToEntity(ItemStockForm form, ItemStockForm beforeForm, String loginUser) {

		ItemStockEntity entity = new ItemStockEntity();

		entity.setStorageStockId(beforeForm.getStockId());
		entity.setItemId(form.getItemId());

		// 在庫数計算
		int newStock = beforeForm.getCurrentStock()
				+ form.getInCount()
				- form.getOutCount();

		entity.setStockQuantity(newStock);
		entity.setReceiveQuantity(beforeForm.getInCount() + form.getInCount());
		entity.setDispatchQuantity(beforeForm.getOutCount() + form.getOutCount());
		entity.setStorageLocation(form.getStorageLocation());

		Date nowDate = commonUtil.nowDate();
		// 更新情報
		entity.setUpdateUser(loginUser);
		entity.setUpdateDate(nowDate);

		// 楽観ロック
		entity.setVersion(beforeForm.getVersion() + 1);

		return entity;
	}

	/**
	 * 在庫登録用
	 * Form → Entity
	 */
	public ItemStockEntity stockFormToEntity(ItemStockForm form, ItemStockForm beforeForm, String loginUser) {

		ItemStockEntity entity = new ItemStockEntity();

		//在庫数
		int stockQuantity = form.getCurrentStock();
		//入庫数
		int requestReceiveQuantity = form.getInCount();

		//出庫数
		int requestDispatchQuantity = form.getOutCount();

		entity.setItemId(form.getItemId());
		entity.setStockQuantity(stockQuantity + requestReceiveQuantity - requestDispatchQuantity);
		entity.setReceiveQuantity(beforeForm.getInCount() + requestReceiveQuantity);
		entity.setDispatchQuantity(beforeForm.getOutCount() + requestDispatchQuantity);

		entity.setStorageLocation(form.getStorageLocation());

		// 現在の日付を生成
		Date nowDate = commonUtil.nowDate();

		entity.setCreateUser(loginUser);
		entity.setCreateDate(nowDate);
		entity.setUpdateUser(loginUser);
		entity.setUpdateDate(nowDate);

		entity.setLogicalDeleteFlg(false);
		entity.setVersion(0);

		return entity;
	}
}
