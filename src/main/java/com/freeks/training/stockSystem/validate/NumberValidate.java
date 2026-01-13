package com.freeks.training.stockSystem.validate;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
/**
 * 「数字のみ入力されているか」をチェックすることを宣言
 * 数値チェック用バリデーションアノテーション
 *
 * Form のフィールドに付与することで、
 * NumberValidateImpl による数値チェックが実行される。
 *
 * 主に以下をチェックする：
 * ・数字以外の文字が含まれていないか
 * ・前後に空白が含まれていないか
 *
 * ※ 必須チェックは @NotBlank に委ねる
 */
@Documented
@Constraint(validatedBy = NumberValidateImpl.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface NumberValidate {

    String message() default "{Valid.FailInputValue}";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}