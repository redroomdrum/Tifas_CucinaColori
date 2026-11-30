package utils;

import java.util.Calendar;
import java.util.GregorianCalendar;

public class Utils
{
	public static String getTimestampNowIta() {
		String out = "";
		
		Calendar calendar = new GregorianCalendar();
		
		int ore = calendar.get(Calendar.HOUR_OF_DAY);
		int minuti = calendar.get(Calendar.MINUTE);
		int secondi = calendar.get(Calendar.SECOND);
		
		int giorno = calendar.get(Calendar.DAY_OF_MONTH);
		int mese = calendar.get(Calendar.MONTH);
		int anno = calendar.get(Calendar.YEAR);
		
		out =  giorno+ "-" + (mese + 1) +"-" + anno + " " + ore + ":" + minuti + ":" + secondi;
		
		return out;
	}
}
