package com.freeks.training.stockSystem.validate;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
/**
 * 実際に「半角英数字かどうか」を判定するクラス
 * HalfAlphaNumValidate の実装クラス
 *
 * アノテーションが付与されたフィールドの値に対して、
 * 半角英数字チェックを行う。
 */
public class HalfAlphaNumValidateImpl implements ConstraintValidator
<HalfAlphaNumValidate,String>{

	/**
     * 入力値の妥当性チェックを行う
     *
     * @param value   画面から入力された値
     * @param context バリデーションコンテキスト
     * @return true  : チェックOK
     *         false : チェックNG（エラー）
     */
	@Override
	public boolean isValid(String value,ConstraintValidatorContext context) {
		 // ===== NULLチェック =====
		if(value==null) {
			return true; // 必須チェックは @NotBlank に任せる
		}
		 // ===== 空文字チェック =====
		// 空文字は OK（@NotBlank を併用する想定）
        if (value.isEmpty()) {
            return true;
        }

        // ===== 全角スペースチェック =====
     // 前後にスペースがある場合はNG
        if (value.trim().isEmpty()) {
            return false;
        }

        // ===== 先頭・末尾スペースチェック =====
        if (!value.equals(value.trim())) {
            return false;
        }

        // ===== 半角英数字チェック =====
     // 半角英数字のみ許可
        return value.matches("^[a-zA-Z0-9]+$");
    
	}
	
}
