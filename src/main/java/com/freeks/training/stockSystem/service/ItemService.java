package com.freeks.training.stockSystem.service;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freeks.training.stockSystem.converter.ItemConverter;
import com.freeks.training.stockSystem.converter.ItemStockConverter;
import com.freeks.training.stockSystem.entity.ItemInfoEntity;
import com.freeks.training.stockSystem.entity.ItemStockEntity;
import com.freeks.training.stockSystem.form.ItemInfoForm;
import com.freeks.training.stockSystem.form.ItemListForm;
import com.freeks.training.stockSystem.form.ItemStockForm;
import com.freeks.training.stockSystem.mapper.ItemInfoMapper;
import com.freeks.training.stockSystem.util.MessageEnum;
import com.freeks.training.stockSystem.util.ResultEnum;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ItemService {
	@Autowired
	private ItemInfoMapper itemInfoMapper;
	@Autowired
	private ItemConverter itemConverter;
	@Autowired
	private ItemStockConverter itemStockConverter;
	

	public ItemListForm getItemListAll() {

		ItemListForm itemListForm = new ItemListForm();

		try {
			List<ItemInfoEntity> entityList = itemInfoMapper.getFindAll();

			if (entityList == null || entityList.size() == 0) {
				itemListForm.setErrMsg(MessageEnum.ITEM_INFO_NOT_FOUND.getMessage());

			} else {
				List<ItemInfoForm> formList = itemConverter.entityListToFormList(entityList);
				itemListForm.setItemInfoFormList(formList);
			}

		} catch (Exception e) {
			e.printStackTrace();
			String errorMessage = MessageEnum.SYSTEM_ERROR_GET_DB_DATA.getMessage();
			itemListForm.setErrMsg(errorMessage + ":" + e.getMessage());

		}
		return itemListForm;

	}

	// 商品名重複チェック
	public boolean checkDuplicateItemName(String requestItemName) {

		// DBに同じ商品名が存在するかチェック
		boolean exists = checkItemExistsInDB(requestItemName);

		// 重複していたら true、問題なければ false
		return exists;
	}

	// DBから商品名が重複しているか確認するためのメソッド
	private boolean checkItemExistsInDB(String itemName) {

		// DB接続コードを記述し、商品名が存在するか確認
		// 仮に、SQLで名前が一致するアイテムが存在する場合trueを返すと仮定
		String sql = "SELECT COUNT(*) FROM items WHERE item_name = ?";//? =あとでJavaから値を入れる場所

		// 仮のDBクエリ実行
		// executeDatabaseQueryはDBクエリ実行用の仮のメソッド
		int count = executeDatabaseQuery(sql, itemName);

		// アイテムが存在する場合、trueを返します
		return count > 0;
	}

	// 仮の DB 実行メソッド（実際の JDBC や MyBatis に置き換える）
	private int executeDatabaseQuery(String sql, String param) {
		// ここでは実際の DB 処理は省略
		return 0; // とりあえず「存在しない」として返す
	}

	// 商品情報登録
	// requestForm＝画面からもらうもの
	public ItemListForm createItem(ItemInfoForm requestForm, String loginUser) {

		//処理結果を画面に返すための箱
		ItemListForm resultForm = new ItemListForm();

		try {
			// ★ 商品名重複チェック
			boolean isDuplicate = checkDuplicateItemName(requestForm.getItemName());

			if (isDuplicate) {
				// 商品名が重複している場合はエラーメッセージをセットして終了
				resultForm.setErrMsg(ResultEnum.DUPLICATE_ITEM_NAME.name());
				return resultForm;
			}

			// 登録用 Form → Entity
			ItemInfoEntity entity = itemConverter.insertFormToEntity(requestForm, loginUser);

			// DB 登録
			int insertCount = itemInfoMapper.insert(entity);

			if (insertCount == 0) {
				
				// 登録失敗
				resultForm.setErrMsg(ResultEnum.FAILED_ITEM_DATABASE.name());
				return resultForm;
			}
			
			// 登録成功
			resultForm.setSysMsg(ResultEnum.SUCCESS_ITEM_DATA_BASE.name());

			//  最新商品一覧を取得して Form に変換
			//商品一覧取得
			List<ItemInfoEntity> entityList = itemInfoMapper.getFindAll();
			// Entity → Form に変換（Converterに丸投げ）
			List<ItemInfoForm> itemList = itemConverter.entityListToFormList(entityList);

			//取得した一覧を 画面用Formにセット
			resultForm.setItemInfoFormList(itemList);

		} catch (Exception e) {
			e.printStackTrace();
			// 予期せぬエラーが発生した場合
			resultForm.setErrMsg(ResultEnum.FAILED_ITEM_DATABASE.name());
		}

		return resultForm;

	}

	//商品IDから商品情報を取得
	public ItemInfoForm getItemDetail(int itemId) {

		ItemInfoForm form = new ItemInfoForm();

		try {
			// DBから商品情報を取得
			ItemInfoEntity entity = itemInfoMapper.findByItemId(itemId);

			if (entity == null) {
				//if (!found) は「もし商品が見つかっていなければ」という意味
				form.setSysMsg(ResultEnum.ITEM_INFO_NOT_FOUND.name());
				return form;
			}

			// Entity → Form に変換(Converterに任せる)
			form = itemConverter.entityToForm(entity);

			//try の中に書いた処理で何か予期せぬエラー（例外）が起きた場合、起きた例外の情報を e に格納する
		} catch (Exception e) {

			// ErrMsgにメッセージをセットする
			form.setErrMsg(ResultEnum.SYSTEM_ERROR_GET_DB_DATA.name());
		}
		return form;
	}

	//在庫情報確認処理
	public ItemStockForm getItemStock(int itemId) {

		ItemStockForm form = new ItemStockForm();

		try {
			// DBから在庫情報を取得
			ItemStockEntity entity = itemInfoMapper.findStockByItemId(itemId);

			if (entity == null) {
				// 在庫情報が見つからなかった場合のメッセージをセット
				form.setErrMsg(ResultEnum.STOCK_INFO_NOT_FOUND.name());
				return form;
			}

			// ★ 変換は Converter に丸投げ
			form = itemStockConverter.entityToForm(entity);

		} catch (Exception e) {
			e.printStackTrace();
			form.setErrMsg(ResultEnum.SYSTEM_ERROR_GET_DB_DATA.name());
		}

		return form;
	}

	//更新情報確認処理
	public String updateCheck(ItemStockForm beforeForm, ItemStockForm afterForm) {
		
		// 変更があるかチェック   「更新前」と「更新後」が 完全に同じか を判定する
		boolean isSame =
				//「3項目すべて同じか？」をチェック(全部同じときだけ true)

				//更新前の商品名 更新後の商品名
				Objects.equals(beforeForm.getCurrentStock(), afterForm.getCurrentStock()) &&
				//在庫数が同じか？
						Objects.equals(beforeForm.getInCount(), afterForm.getInCount()) &&
						//価格が同じか？
						Objects.equals(beforeForm.getStorageLocation(), afterForm.getStorageLocation());

		if (isSame) {
			// 更新箇所なし
			return MessageEnum.STOCK_NOUPDATE_INFO.getMessage();
		}
		
		// 更新後の在庫数チェック 在庫数計算
		int newStock = beforeForm.getCurrentStock() + afterForm.getInCount() - afterForm.getOutCount();

		if (newStock < 0) {
			//更新後の在庫数が マイナスになるかチェック
			return MessageEnum.STOCK_QUANTITY_SHORTAGE.getMessage();
		}

		// 問題なし
		return null;
	}

	//在庫情報更新処理
	public ItemListForm updateItemStock(ItemStockForm requestForm, ItemStockForm beforeForm, String loginUser) {

		//画面に返す結果用Form、メッセージ・商品一覧をここに詰める
		ItemListForm resultForm = new ItemListForm();

		//エラーが起きても画面が落ちないようにする
		try {
			// 更新後の在庫数チェック 在庫数計算
			int newStock = beforeForm.getCurrentStock() + requestForm.getInCount() - requestForm.getOutCount();
			
			// Form → Entity に変換
			ItemStockEntity entity =itemStockConverter.formToEntity(requestForm,newStock,loginUser);

			//updateCount = 更新された行数
			//DBのUPDATE文を実行
			int updateCount = itemInfoMapper.updateStock(entity);

			if (updateCount > 0) {

				// DB更新が成功したので成功メッセージをFormにセット
				resultForm.setSysMsg(MessageEnum.SUCCESS_STOCK_DATA_BASE.getMessage());
			} else {
				// 更新失敗(UPDATEが0件、更新できなかった)
				resultForm.setErrMsg(MessageEnum.FAILED_STOCK_DATABASE.getMessage());
			}

			//  商品一覧取得(更新後の最新状態を画面に出すため商品一覧を再取得)
			List<ItemInfoEntity> entityList = itemInfoMapper.getFindAll();

			//取得した一覧を 画面用Formにセット
			resultForm.setItemInfoFormList(itemConverter.entityListToFormList(entityList));

		} catch (Exception e) { //try の中に書いた処理で何か予期せぬエラー（例外）が起きた場合起きた例外の情報を e に格納する

			//  システムエラー用メッセージを表示
			resultForm.setErrMsg(MessageEnum.SYSTEM_ERROR_GET_DB_DATA.getMessage());
		}

		return resultForm;
	}

	//@Transactional= 一連のDB処理を「全部成功」か「全部失敗」にする仕組み
	@Transactional
	//商品情報削除処理
	public ItemListForm deleteItem(ItemInfoForm itemInfoForm) {

		//削除処理の結果をまとめて画面に返す入れ物
		ItemListForm resultForm = new ItemListForm();

		try {
			//  在庫情報削除
			int stockDeleteCount = itemInfoMapper.deleteStockByItemId(itemInfoForm.getItemId());

			//  商品情報削除
			int itemDeleteCount = itemInfoMapper.deleteItemByItemId(itemInfoForm.getItemId());

			//  削除結果判定
			if (itemDeleteCount > 0 && stockDeleteCount > 0) {
				// 在庫削除成功
				resultForm.setErrMsg(MessageEnum.SUCCESS_DELETE_ITEM.getMessage());
			} else {
				// 在庫がなかった or 削除失敗
				resultForm.setErrMsg(MessageEnum.FAILED_DELETE_ITEM.getMessage());

			}
			// 商品一覧取得
			List<ItemInfoEntity> entityList = itemInfoMapper.getFindAll();


			//  Form に商品一覧を設定
			resultForm.setItemInfoFormList(itemConverter.entityListToFormList(entityList));

		} catch (Exception e) {
			log.error("商品削除処理エラー", e);

			//予期せぬエラーが出た場合システムエラー用メッセージを表示
			resultForm.setErrMsg(MessageEnum.SYSTEM_ERROR_GET_DB_DATA.getMessage());
		}
		return resultForm;

	}

}
