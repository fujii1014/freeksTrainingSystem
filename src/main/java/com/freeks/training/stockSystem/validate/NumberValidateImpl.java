package com.freeks.training.stockSystem.validate;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
/**
 * 入力値が「数字のみ」かどうかを判定する
 * NumberValidate の実装クラス
 *
 * アノテーションが付与されたフィールドの値に対して、
 * 数値チェックを行う。
 */
public class NumberValidateImpl
implements ConstraintValidator<NumberValidate, String> {

@Override
public boolean isValid(String value, ConstraintValidatorContext context) {

// null は必須チェックに任せる
if (value == null) {
    return true;
}

// 空文字は OK（@NotBlank がある場合）
if (value.isEmpty()) {
    return true;
}

// 前後スペース NG
if (!value.equals(value.trim())) {
    return false;
}

// 数字のみ許可
return value.matches("^[0-9]+$");
}
}
