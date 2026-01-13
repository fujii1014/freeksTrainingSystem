package com.freeks.training.stockSystem.session;
//ログイン中（1セッション）の間だけデータを保持する箱
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import com.freeks.training.stockSystem.form.ItemInfoForm;
import com.freeks.training.stockSystem.form.ItemStockForm;

import lombok.Data;

@Component //Springに「このクラスは管理対象のBeanですよ」と教える,自動で生成され、Controllerなどから使える

@SessionScope
//ユーザーのセッション単位で1つだけ生成 (Aさん → Aさん専用の ItemSession)
//同じユーザーのリクエスト中は 同じインスタンス
//セッションが切れると破棄される

@Data
//getter / setter / toString / equals / hashCode を自動生成する
public class ItemSession {
	
	// 商品情報入力画面で使用するForm
    // 画面遷移しても値を保持するため、Sessionに保存する
	private ItemInfoForm itemInfoForm;
	
	 // 在庫情報入力画面で使用するForm
    // 商品情報と同様に、セッション中は値を保持する
	private ItemStockForm itemStockForm;
	
	// 商品情報Form・在庫情報Formの両方を初期化する
    // 登録完了後や「最初からやり直す」タイミングで呼ばれる
	public void clearItemForms() {
		this.itemInfoForm=null;
		this.itemStockForm=null;
	}
	
	// 在庫情報Formのみ初期化する
    // 在庫情報だけ再入力させたい場合に使用する
	public void clearItemStockForm() {
		this.itemStockForm=null;
	}

}
