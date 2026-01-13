package com.freeks.training.stockSystem.validate;

import jakarta.validation.ConstraintValidatorContext;

import org.springframework.stereotype.Component;
/**
 * 複数のバリデーションで使い回せるチェック処理をまとめる
 * バリデーション用共通チェッククラス
 *
 * 各バリデーションImplクラスから呼び出して使用する。
 * チェックロジックを集約することで、修正時の影響範囲を最小限にする。
 */
@Component
public class ValidationItem {
	/**
	*null判定チェック
	*
	* @param obj
	* @return
	*/
	public boolean isNull(Object obj) {
	return obj == null;
	}
	/**
	* 文字列が空かチェック
	*
	* @param value
	* @return
	*/
	public boolean isEmpty(String value) {
	return value.isEmpty();
	}
	/**
	* バリデーションエラー生成処理
	*
	* @param msg エラーメッセージ
	* @param context バリデータ情報
	* @return 常䛻falseを返す
	*/
	public boolean isBlank(String str) {
        return str.trim().isEmpty();
    }

    public boolean isFirstSpace(String str) {
        return str.startsWith(" ");
    }

    public boolean isLastSpace(String str) {
        return str.endsWith(" ");
    }

    public boolean isBetween(String str, int min, int max) {
        return str.length() < min || str.length() > max;
    }
    
	public boolean createErrorWithMsg(String msg, ConstraintValidatorContext context) {
	//デフォルト䛾エラーメッセージを無効化
	context.disableDefaultConstraintViolation();
	//バリデーション䛾独自エラーメッセージ設定
	context.buildConstraintViolationWithTemplate(msg).addConstraintViolation();
	return false;
	}
	
	public static boolean isHalfAlphaNum(String value) {
		 return value.matches("^[a-zA-Z0-9]+$");
	}
}
