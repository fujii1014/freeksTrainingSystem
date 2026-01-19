package com.freeks.training.stockSystem.converter;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.freeks.training.stockSystem.entity.ItemStockEntity;
import com.freeks.training.stockSystem.form.ItemStockForm;
import com.freeks.training.stockSystem.util.CommonUtil;

//在庫情報用

@Component
public class ItemStockConverter {
	
	@Autowired
	CommonUtil commonUtil;

	// Entity → Form（在庫確認用）
	public ItemStockForm entityToForm(ItemStockEntity entity) {

		ItemStockForm form = new ItemStockForm();

		form.setStockId(entity.getStorageStockId());
		form.setItemId(entity.getItemId());
		form.setCurrentStock(entity.getStockQuantity());
		form.setStorageLocation(entity.getStorageLocation());
		form.setCreateUser(entity.getCreateUser());
		form.setCreateDate(commonUtil.convertDateToStrDate(entity.getCreateDate()));
		form.setUpdateUser(entity.getUpdateUser());
		form.setUpdateDate(commonUtil.convertDateToStrDate(entity.getUpdateDate()));

		// Entity にない項目は初期値
		form.setInCount(0);
		form.setOutCount(0);

		return form;
	}

	public ItemStockEntity formToEntity(ItemStockForm form, int newStock, String loginUser) {

		ItemStockEntity entity = new ItemStockEntity();
		entity.setItemId(form.getItemId());
	    entity.setStockQuantity(newStock);
	    entity.setReceiveQuantity(form.getInCount());
	    entity.setDispatchQuantity(form.getOutCount());
	    entity.setStorageLocation(form.getStorageLocation());

	    entity.setCreateUser(loginUser);
	    entity.setCreateDate(new Date());
	    entity.setUpdateUser(loginUser);
	    entity.setUpdateDate(new Date());

	    entity.setLogicalDeleteFlg(false);
	    entity.setVersion(0);

		return entity;

	}
}
