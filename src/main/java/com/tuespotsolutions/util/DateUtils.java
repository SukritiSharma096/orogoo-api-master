package com.tuespotsolutions.util;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.TimeZone;

public class DateUtils {

	public static java.sql.Date getCurrentDateTimeInAsiaTimeZone() {
		// create a java calendar instance
		Calendar calendar = Calendar.getInstance();

		// get a java date (java.util.Date) from the Calendar instance.
		// this java date will represent the current date, or "now".
		java.util.Date currentDate = calendar.getTime();

		// now, create a java.sql.Date from the java.util.Date
		Date date = new java.sql.Date(currentDate.getTime());
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			// SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String dates = sdf.format(date);
			System.out.println(dates);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return date;
	}

	public static java.util.Date getCurrentDateTimeInAsiaTimeZoneWithUtilDate() {
		java.util.Date responseDate = new java.util.Date();
		try {
			java.util.Date utilDate = new java.util.Date();
			TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
			SimpleDateFormat timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			timeStamp.setTimeZone(istTimeZone);
			String sqlDate = timeStamp.format(utilDate.getTime());
			responseDate = timeStamp.parse(sqlDate);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return responseDate;
	}

	public static void main(String[] args) {
		try {
			System.out.println("Converted java.sql.Timestamp: " + getCurrentDateTimeInAsiaTimeZoneWithUtilDate());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
