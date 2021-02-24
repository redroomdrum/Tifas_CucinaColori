package silos;

import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class ControllaGiac
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final String dataStartCheck = "2019-12-01";
	private final String dataEndCheck = "2020-01-01";
	private final String dataEndCheck_scatole = "2020-01-31 23:59:59";
	private final TreeMap<String, Double> tm_prod2giac = new TreeMap<>();
	private final TreeMap<String, Double> tm_prod2giac_start = new TreeMap<>();
	private final TreeMap<String, Double> tm_prod2scatole_chiuse_start = new TreeMap<>();
	private final TreeMap<String, Double> tm_prod2scatole_aperte = new TreeMap<>();
	
	public static void main(String[] args)
	{
		SwitchDB.getIstance().setDbTifas("tifas");
		ControllaGiac controllaGiac = new ControllaGiac();
		
		controllaGiac.run();
	}
	
	public void run()
	{
		loadDatiGiac();
		loadDatiScatoleChiuseStart();
		loadDatiScatoleAperte();
		loadDatiGiacStart();
		performCheck();
	}
	
	private void loadDatiGiac()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT pcg.codice_prodotto, pcg.codice_fornitore, pcg.qta " +
					"FROM prodotti_giacenza pcg, archivio_prodotti ap, archivio_prodotti2fornitore ap2f " +
					"WHERE pcg.codice_prodotto = ap.codice " +
					"AND pcg.codice_fornitore = ap2f.codice_fornitore " +
					"AND pcg.codice_prodotto = ap2f.codice_prodotto " +
					"AND ap.codice = ap2f.codice_prodotto " +
					//"AND ap.id_progr_cc IS NOT NULL " +
					"AND pcg.data_giacenza = '" + dataEndCheck + "'";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
					tm_prod2giac.put(tm_res.get("pcg.codice_prodotto") + ";" + tm_res.get("pcg.codice_fornitore"),
							Double.parseDouble(tm_res.get("pcg.qta")));
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	private String getStartYearDate()
	{
		return (LocalDate.now().getYear()) + "-01-01";
	}
	
	private void loadDatiScatoleAperte()
	{
		ArrayList<String> al_key_set = new ArrayList<>(tm_prod2giac.keySet());
		String sql_select_aperture = "SELECT id_prodotto, codice_fornitore, SUM(peso_lotto) " +
				"FROM prodotti_uso_cc " +
				"WHERE data_inserimento >= '" + getStartYearDate() + " 00:00:00' " +
				"AND data_inserimento <= '" + dataEndCheck_scatole + "' " +
				"AND (id_prodotto, codice_fornitore) IN (";
		
		for (int i = 0; i < al_key_set.size(); i++)
		{
			String codice_prodotto = al_key_set.get(i).split(";")[0];
			String codice_fornitore = al_key_set.get(i).split(";")[1];
			
			if (i == 0)
				sql_select_aperture += "('" + codice_prodotto + "', '" + codice_fornitore + "')";
			else
				sql_select_aperture += ", ('" + codice_prodotto + "', '" + codice_fornitore + "')";
		}
		
		sql_select_aperture += ") " +
				"GROUP BY id_prodotto, codice_fornitore";
		try
		
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			System.out.println(sql_select_aperture);
			Vector<Hashtable<String, String>> v_res_aperture = con.getResult(sql_select_aperture);
			
			con.close();
			
			if (v_res_aperture != null && !v_res_aperture.isEmpty())
				for (Hashtable<String, String> ht_res : v_res_aperture)
					tm_prod2scatole_aperte.put(ht_res.get("id_prodotto") + ";" + ht_res.get("codice_fornitore"),
							Double.parseDouble(ht_res.get("SUM(peso_lotto)")));
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	private void loadDatiScatoleChiuseStart()
	{
		ArrayList<String> al_key_set = new ArrayList<>(tm_prod2giac.keySet());
		String sql_select_magazzino = "SELECT codice_prodotto, codice_fornitore, SUM(peso_lotto * numero_lotti) " +
				"FROM prodotti_magazzino " +
				"WHERE (codice_prodotto, codice_fornitore) IN (";
		String sql_select_arrivi = "SELECT codice_prodotto, codice_fornitore, SUM(peso_lotto * numero_lotti) " +
				"FROM prodotti_in " +
				"WHERE data_arrivo >= '" + getStartYearDate() + "' " +
				"AND (codice_prodotto, codice_fornitore) IN (";
		String sql_select_aperture = "SELECT id_prodotto, codice_fornitore, SUM(peso_lotto) " +
				"FROM prodotti_uso_cc " +
				"WHERE data_inserimento >= '" + getStartYearDate() + "' " +
				"AND (id_prodotto, codice_fornitore) IN (";
		String sql_select_resi = "SELECT codice_prodotto, codice_fornitore, SUM(peso) " +
				"FROM prodotti_out " +
				"WHERE data_uscita >= '" + getStartYearDate() + " 00:00:00' " +
				"AND (codice_prodotto, codice_fornitore) IN (";
		
		for (int i = 0; i < al_key_set.size(); i++)
		{
			String codice_prodotto = al_key_set.get(i).split(";")[0];
			String codice_fornitore = al_key_set.get(i).split(";")[1];
			
			if (i == 0)
			{
				sql_select_magazzino += "('" + codice_prodotto + "', '" + codice_fornitore + "')";
				sql_select_arrivi += "('" + codice_prodotto + "', '" + codice_fornitore + "')";
				sql_select_aperture += "('" + codice_prodotto + "', '" + codice_fornitore + "')";
				sql_select_resi += "('" + codice_prodotto + "', '" + codice_fornitore + "')";
			}
			else
			{
				sql_select_magazzino += ", ('" + codice_prodotto + "', '" + codice_fornitore + "')";
				sql_select_arrivi += ", ('" + codice_prodotto + "', '" + codice_fornitore + "')";
				sql_select_aperture += ", ('" + codice_prodotto + "', '" + codice_fornitore + "')";
				sql_select_resi += ", ('" + codice_prodotto + "', '" + codice_fornitore + "')";
			}
		}
		
		sql_select_magazzino += ") " +
				"GROUP BY codice_prodotto, codice_fornitore";
		sql_select_arrivi += ") " +
				"GROUP BY codice_prodotto, codice_fornitore";
		sql_select_aperture += ") " +
				"GROUP BY id_prodotto, codice_fornitore";
		sql_select_resi += ") " +
				"GROUP BY codice_prodotto, codice_fornitore";
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			System.out.println(sql_select_magazzino);
			System.out.println(sql_select_arrivi);
			System.out.println(sql_select_aperture);
			System.out.println(sql_select_resi);
			Vector<Hashtable<String, String>> v_res_mag = con.getResult(sql_select_magazzino);
			Vector<Hashtable<String, String>> v_res_arrivi = con.getResult(sql_select_arrivi);
			Vector<Hashtable<String, String>> v_res_aperture = con.getResult(sql_select_aperture);
			Vector<Hashtable<String, String>> v_res_resi = con.getResult(sql_select_resi);
			
			con.close();
			
			TreeMap<String, Double> tm_temp_mag = new TreeMap<>();
			TreeMap<String, Double> tm_temp_aperture = new TreeMap<>();
			TreeMap<String, Double> tm_temp_arrivi = new TreeMap<>();
			TreeMap<String, Double> tm_temp_resi = new TreeMap<>();
			
			if (v_res_mag != null && !v_res_mag.isEmpty())
				for (Hashtable<String, String> ht_res : v_res_mag)
					tm_temp_mag.put(ht_res.get("codice_prodotto") + ";" + ht_res.get("codice_fornitore"),
							Double.parseDouble(ht_res.get("SUM(peso_lotto * numero_lotti)")));
			
			if (v_res_arrivi != null && !v_res_arrivi.isEmpty())
				for (Hashtable<String, String> ht_res : v_res_arrivi)
					tm_temp_arrivi.put(ht_res.get("codice_prodotto") + ";" + ht_res.get("codice_fornitore"),
							Double.parseDouble(ht_res.get("SUM(peso_lotto * numero_lotti)")));
			
			if (v_res_aperture != null && !v_res_aperture.isEmpty())
				for (Hashtable<String, String> ht_res : v_res_aperture)
					tm_temp_aperture.put(ht_res.get("id_prodotto") + ";" + ht_res.get("codice_fornitore"),
							Double.parseDouble(ht_res.get("SUM(peso_lotto)")));
			
			if (v_res_resi != null && !v_res_resi.isEmpty())
				for (Hashtable<String, String> ht_res : v_res_resi)
					tm_temp_resi.put(ht_res.get("codice_prodotto") + ";" + ht_res.get("codice_fornitore"),
							Double.parseDouble(ht_res.get("SUM(peso)")));
				
			for (String s : al_key_set)
			{
				double mag = tm_temp_mag.getOrDefault(s, 0d);
				double arrivi = tm_temp_arrivi.getOrDefault(s, 0d);
				double aperture = tm_temp_aperture.getOrDefault(s, 0d);
				double resi = tm_temp_resi.getOrDefault(s, 0d);
				double tot = resi + mag + aperture - arrivi;
				
				if (tot < 0d)
					tot = 0d;
				
				tm_prod2scatole_chiuse_start.put(s, tot);
			}
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	private void loadDatiGiacStart()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT pcg.codice_prodotto, pcg.codice_fornitore, pcg.qta " +
					"FROM prodotti_giacenza pcg, archivio_prodotti ap, archivio_prodotti2fornitore ap2f " +
					"WHERE pcg.codice_prodotto = ap.codice " +
					"AND pcg.codice_fornitore = ap2f.codice_fornitore " +
					"AND pcg.codice_prodotto = ap2f.codice_prodotto " +
					"AND ap.codice = ap2f.codice_prodotto " +
					//"AND ap.id_progr_cc IS NOT NULL " +
					"AND pcg.data_giacenza = '" + dataStartCheck + "'";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
					tm_prod2giac_start.put(tm_res.get("pcg.codice_prodotto") + ";" + tm_res.get("pcg.codice_fornitore"),
							Double.parseDouble(tm_res.get("pcg.qta")) + tm_prod2scatole_chiuse_start.getOrDefault(tm_res.get("pcg.codice_prodotto") + ";" + tm_res.get("pcg.codice_fornitore"), 0d));
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	private void performCheck()
	{
		for (Map.Entry<String, Double> entry : tm_prod2giac.entrySet())
		{
			double d_val_max = tm_prod2giac_start.getOrDefault(entry.getKey(), 0d) + tm_prod2scatole_aperte.getOrDefault(entry.getKey(), 0d);
			
			if (entry.getValue() > d_val_max)
				System.err.println("Prodotto: " + entry.getKey() + " Giac inserita: " + entry.getValue() + " Giac max: " + d_val_max);// + " Giac al 31-12-2019: " + tm_prod2scatole_chiuse_start.getOrDefault(entry.getKey(), 0d));
			
			//System.err.println("Prodotto: " + entry.getKey() + " Giac inserita: " + (entry.getValue() + tm_prod2scatole_chiuse_start.getOrDefault(entry.getKey(), 0d)));
		}
	}
}