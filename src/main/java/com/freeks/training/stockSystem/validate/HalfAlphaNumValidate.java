package com.freeks.training.stockSystem.validate;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * 「この項目は半角英数字チェックを行う」ことを宣言するためのアノテーション
 * 半角英数字チェック用バリデーションアノテーション
 *
 * Form のフィールドに付与することで、
 * HalfAlphaNumValidateImpl による入力チェックが実行される。
 *
 * 主に以下をチェックする：
 * ・全角文字が含まれていないか
 * ・前後に空白が含まれていないか
 * ・半角英数字のみで構成されているか
 *
 * ※ 必須チェック（未入力）は @NotBlank に委ねる
 */
@Documented
@Constraint(validatedBy = HalfAlphaNumValidateImpl.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface HalfAlphaNumValidate {

	/** エラーメッセージ（messages.properties から取得） */
	String message() default "{Valid.FailInputValue}";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
