package com.freeks.training.stockSystem.util;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.stereotype.Component;

@Component
public class CommonUtil {
	//日付フォーマット
	private SimpleDateFormat sdFormat = new SimpleDateFormat("yyyy/MM/dd");
	/**
	* Date型をString型䛻変換
	* @param date
	* @return
	*/
	public String convertDateToStrDate(Date date) {
	// nullチェック
	if (date == null) {
	return null;
	}
	// フォーマット䛻成型
	String strDate = sdFormat.format(date);
	return strDate;
	}
	
	
	public Date nowDate() {
		// java.util.Dateの現在日時を返す
		return new Date();
	}
}
