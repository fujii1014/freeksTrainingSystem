package com.freeks.training.stockSystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.freeks.training.stockSystem.form.ItemInfoForm;
import com.freeks.training.stockSystem.form.ItemListForm;
import com.freeks.training.stockSystem.form.ItemStockForm;
import com.freeks.training.stockSystem.service.ItemService;
import com.freeks.training.stockSystem.session.ItemSession;

@Controller
@SessionAttributes({"itemInfoForm","itemStockForm"})
public class ItemController {
	@Autowired
	private ItemService itemService;
	//ItemService というクラスのインスタンスを Controller に注入

	// ログイン中ユーザーのセッション情報を保持する ItemSession を注入
	// 画面遷移中の商品情報・在庫情報の保持に使用
	@Autowired
	private ItemSession itemSession;

	@GetMapping("/itemList")
	public String itemList(Model model) {

	    ItemListForm itemListForm;

	    // ★ FlashAttribute があればそれを使う
	    if (model.containsAttribute("itemListForm")) {
	        itemListForm = (ItemListForm) model.getAttribute("itemListForm");
	    } else {
	        itemListForm = new ItemListForm();
	    }

	    // ★ 一覧は常に最新を取得
	    ItemListForm dbForm = itemService.getItemListAll();
	    itemListForm.setItemInfoFormList(dbForm.getItemInfoFormList());

	    model.addAttribute("itemListForm", itemListForm);

	    return "stockSystem/itemList";
	}


	//商品情報登録画面遷移処理
	@GetMapping("/itemInsert")
	public String itemInsert(Model model) {
		if (model.containsAttribute("itemInfoForm")) {
			return "stockSystem/itemInsert";
		}
		model.addAttribute("itemInfoForm", new ItemInfoForm());
		return "stockSystem/itemInsert";

	}

	//商品情報登録処理
	@PostMapping("/itemCreate")
	public String itemCreate(
			// 画面から送信された商品情報を受け取るForm
			// @Validated により Form クラスに書いたバリデーションが実行される
			@Validated @ModelAttribute ItemInfoForm itemInfoForm, //←これがバリデーション対象

			// バリデーション結果を保持するオブジェクト
			BindingResult result,

			// リダイレクト先へ一時的に値を渡すためのオブジェクト
			RedirectAttributes re, Model model,

			// セッション完了を通知するためのオブジェクト
			SessionStatus sessionStatus) {

		// Form に設定した @NotBlank などのチェックでエラーが1つでもあれば true を返す
		if (result.hasErrors()) {
			//BindingResultにエラーが１つでもあるかどうかを返すbooleanメソッド
			//BindingResult result でエラーがあれば入力画面に戻す
			re.addFlashAttribute("itemInfoForm", itemInfoForm);
			//「リダイレクト先の画面に、フォームの中身を一時的に渡す」 ための命令
			re.addFlashAttribute("org.springframework.validation.BindingResult.itemInfoForm", result);
			//"org.springframework.validation.BindingResult." + フォームオブジェクト名←Spring MVC で 
			//リダイレクト後にフォームのバリデーションエラーを保持して表示するための特別なキー

			// 商品登録画面に戻す
			return "redirect:/itemInsert";
		}

		// 商品名重複チェック、DB登録などの業務処理は
		// すべて Service に任せる
		// DBに商品を登録
		ItemListForm resultForm = itemService.createItem(itemInfoForm, "loginUser");

		// Service側でエラーが発生していた場合
		if (resultForm.getErrMsg() != null) {

			// 入力内容を保持したまま画面に戻す
			re.addFlashAttribute("itemInfoForm", itemInfoForm);

			// Serviceで設定されたエラーメッセージを画面に渡す
			re.addFlashAttribute("errorMessage", resultForm.getErrMsg());

			// 再度、商品登録画面へ
			return "redirect:/itemInsert";
		}

		// 成功メッセージを一覧画面へ渡す
		ItemListForm listForm = new ItemListForm();
		listForm.setSysMsg("商品情報を登録しました");

		// FlashAttribute に詰める
		re.addFlashAttribute("itemListForm", listForm);
		
		//セッションをクリア
		// セッションスコープで管理している情報を破棄する
		// 登録完了後に古い情報が残らないようにするため
		sessionStatus.setComplete();

		// 完了画面や商品一覧にリダイレクト
		return "redirect:/itemList";

	}

	//商品情報詳細画面遷移処理
	//URL に渡された商品IDをもとに、商品詳細画面を表示する処理
	@GetMapping("/itemDetail/{itemId}")

	//@PathVariable はURL に書かれた値を Java の変数として使うための仕組み
	public String itemDetail(@PathVariable int itemId, Model model) {

		// セッションから商品情報を取得
		// すでに商品情報がセッションに保存されているか確認する
		//（画面戻り・再表示時はここで取得できる）
		ItemInfoForm itemInfoForm = itemSession.getItemInfoForm();

		//リダイレクトチェック(初回表示チェック)
		// すでに画面表示用の ItemInfoForm がある場合はそのまま表示
		//初回アクセスかどうかチェック
		if (itemInfoForm == null) {

			// 商品IDをもとに商品情報を取得（Service → DB）
			itemInfoForm = itemService.getItemDetail(itemId);

			// 取得した商品情報をセッションに保存
			//（以降の画面遷移・再表示で再利用するため）
			itemSession.setItemInfoForm(itemInfoForm);
		}

		//画面表示用に Model に設定
		// 画面に渡す
		// Thymeleaf / JSP で itemInfoForm を参照できるようにする
		model.addAttribute("itemInfoForm", itemInfoForm);

		// 商品情報詳細画面へ遷移
		return "stockSystem/itemDetail";
	}

	// 在庫情報詳細画面遷移処理
	@GetMapping("/itemStock/{itemId}")
	public String itemStock(@PathVariable int itemId, Model model) {

		// ===== セッションから在庫情報を取得 =====
		// すでに在庫情報がセッションに保存されているか確認する
		//（画面戻り・再表示時はここから取得できる）
		ItemStockForm itemStockForm = itemSession.getItemStockForm();

		//リダイレクトチェック(初回表示チェック)
		// セッションに在庫情報が無い場合のみ、DBから取得する
		if (itemStockForm == null) {

			// 商品IDをもとに在庫情報を取得（Service → DB）
			itemStockForm = itemService.getItemStock(itemId);

			// 取得した在庫情報をセッションに保存
			//（以降の画面遷移・再表示で再利用するため）
			itemSession.setItemStockForm(itemStockForm);
		}

		// 画面（Thymeleaf / JSP）で itemStockForm を参照できるようにする
		model.addAttribute("itemStockForm", itemStockForm);

		// 在庫情報詳細画面へ遷移
		return "stockSystem/itemStock";
	}

	@PostMapping("/stockUpdate")
	public String stockUpdate(@ModelAttribute @Validated ItemStockForm itemStockForm,
			
			// バリデーション結果を保持するオブジェクト
			BindingResult result,

			 // リダイレクト時にデータを一時保持するための入れ物
			RedirectAttributes re,

			Model model,
			
			// セッションを完了（破棄）させるために使用
			SessionStatus sessionStatus) {

		 // ===== 入力チェック（バリデーションエラー） =====
	    // Form の入力内容にエラーがある場合
		if (result.hasErrors()) {

			// 入力途中の値を保持して画面に戻す
			re.addFlashAttribute("itemStockForm", itemStockForm);

			 // エラーメッセージ情報を保持（これがないとエラー表示されない）
			re.addFlashAttribute("org.springframework.validation.BindingResult.itemStockForm", result);

			// 在庫入力画面へリダイレクト
	        // itemId を付けて元の商品に戻す
			return "redirect:/itemStock/" + itemStockForm.getItemId();
		}

		// ===== 更新前の在庫情報をセッションから取得 =====
	    // 画面表示時に Session に保存していた「更新前の在庫情報」
		ItemStockForm beforeForm=itemSession.getItemStockForm();
		
		 // ===== 業務チェック（在庫数・整合性チェックなど） =====
	    // 更新後Form と 更新前Form を比較してチェック
		String errMsg = itemService.updateCheck(beforeForm,itemStockForm);

		// 業務エラーがある場合
		if (errMsg!= null) {

			 // 入力値を保持
			re.addFlashAttribute("itemStockForm", itemStockForm);
			
			// 業務エラーメッセージを画面に表示するため保持
			re.addFlashAttribute("errorMessage", errMsg);

			// 再度在庫入力画面へ
			return "redirect:/itemStock/" + itemStockForm.getItemId();
		}
	
		
		ItemListForm listForm= itemService.updateItemStock(itemStockForm, beforeForm,"freeks");
//		itemStockForm.setInCount(0);
//		itemStockForm.setOutCount(0);
		itemSession.setItemStockForm(itemStockForm);
		
		//listForm.setSysMsg("在庫情報を更新しました");

		model.addAttribute("itemListForm", listForm);
		
		//セッションをクリア
		// セッションスコープで管理している情報を破棄する
		// 登録完了後に古い情報が残らないようにするため
		sessionStatus.setComplete();
	

		// 完了画面や商品一覧にリダイレクト
		return "stockSystem/itemList";

	}
	
	// 商品情報削除処理
	@PostMapping("/itemDelete")
	public String itemDelete(@ModelAttribute ItemInfoForm itemInfoForm, // 画面から渡される商品情報Form
			
			RedirectAttributes redirectAttributes) {
		
		 // ===== 商品情報削除処理 =====
	    // Service に削除処理を委譲（論理削除）
		itemService.deleteItem(itemInfoForm);
		
		// ===== 商品セッションのクリア =====
	    // 商品情報入力・詳細画面で使用していた Form を全て破棄
		itemSession.clearItemForms();
		
		// ===== 在庫セッションのクリア =====
	    // 在庫入力・更新画面で使用していた Form を破棄
		itemSession.clearItemStockForm();
		
		ItemListForm listForm= new ItemListForm();
		
		listForm.setSysMsg("商品情報を削除しました");		
		
		redirectAttributes.addFlashAttribute("itemListForm",listForm);
		
		 // ===== 商品一覧画面へ遷移 =====
	    // 削除後は一覧画面に戻す
		return "redirect:/itemList";
	}

}
