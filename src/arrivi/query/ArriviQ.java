package arrivi.query;

import jfx_table_row.ArriviTRow;
import metodiFX.utils.DateFunction;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.TreeMap;
import java.util.Vector;

public class ArriviQ
{
	private static final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private static final DateFunction dateFunction = DateFunction.getInstance();
	private static final Metodi metodi = new Metodi();
	private static final NetLogger netLogger = NetLogger.getInstance();
	
	public static ArrayList<ArriviTRow> getListaOrdini(String s_temp_nome, String fornitore, LocalDate ld_inizio,
	                                                   LocalDate ld_fine, String num_ddt, LocalDate ld_ddt_inizio,
	                                                   LocalDate ld_ddt_fine)
	{
		StringBuilder s_nome = new StringBuilder();
		
		for (int i = 0; i < s_temp_nome.split(" ").length; i++)
			s_nome.append(s_temp_nome.split(" ")[i]).append("%");
		
		Vector<String> v_par = new Vector<>();
		
		v_par.add("id");
		v_par.add("codice");
		v_par.add("nome");
		v_par.add("fornitore");
		v_par.add("lotto");
		v_par.add("num lotti");
		v_par.add("peso lotto");
		v_par.add("peso tot");
		v_par.add("data arrivo");
		v_par.add("id ordine");
		v_par.add("ddt arrivo");
		v_par.add("ddt data arrivo");
		
		String s_sql = "SELECT pi.id, ap.codice, ap.nome, f.nome,  pi.lotto, pi.numero_lotti, pi.peso_lotto, " +
				"pi.numero_lotti * pi.peso_lotto as peso_tot, pi.data_arrivo, pi.id_ordine, " +
				"pa.ddt_numero, pa.ddt_data " +
				"FROM archivio_prodotti ap " +
				"INNER JOIN archivio_prodotti2fornitore ap2f ON ap.codice = ap2f.codice_prodotto " +
				"INNER JOIN fornitore f ON ap2f.codice_fornitore = f.codice " +
				"INNER JOIN prodotti_ordine po ON ap2f.codice_prodotto = po.id_prodotto " +
				"AND ap2f.codice_fornitore = po.codice_fornitore " +
				"INNER JOIN prodotti_in pi ON pi.codice_prodotto = po.id_prodotto " +
				"AND pi.codice_fornitore = po.codice_fornitore AND po.id = pi.id_ordine " +
				"LEFT JOIN prodotti_arrivo pa ON pa.id = pi.id_arrivo " +
				// MG  archivio_prodotti2fornitore   
				"WHERE ap.codice IS NOT NULL AND ap2f.attivo = 't' ";
		
		if (!s_temp_nome.isEmpty())
			s_sql += "AND (ap.nome LIKE '%" + s_nome + "%' OR "
					+ "ap.codice LIKE '%" + s_nome + "%') ";
		
		if (fornitore != null && !fornitore.isEmpty())
			s_sql += "AND f.nome = '" + fornitore + "' ";
		
		if (ld_inizio != null)
			s_sql += "AND pi.data_arrivo >= '" +
					dateFunction.localDate2String(ld_inizio, "yyyy-MM-dd") + " 00:00:00' ";
		
		if (ld_fine != null)
			s_sql += "AND pi.data_arrivo <= '" +
					dateFunction.localDate2String(ld_fine, "yyyy-MM-dd") + " 23:59:59' ";
		
		if (!num_ddt.isEmpty())
			s_sql += "AND pa.ddt_numero = '" + num_ddt.trim() + "' ";
		
		if (ld_ddt_inizio != null)
			s_sql += "AND pa.ddt_data >= '" +
					dateFunction.localDate2String(ld_ddt_inizio, "yyyy-MM-dd") + " 23:59:59' ";
		
		if (ld_ddt_fine != null)
			s_sql += "AND pa.ddt_data <= '" +
					dateFunction.localDate2String(ld_ddt_fine, "yyyy-MM-dd") + " 23:59:59' ";
		
		s_sql += "ORDER BY pi.data_arrivo DESC, po.data_ordine DESC, f.nome";
		
		try
		{
			ConnessionePG conPG = new ConnessionePG(dbTifas);
			Vector<Hashtable<String, String>> v_res = conPG.getResult(s_sql, v_par);
			
			conPG.close();
			
			ArrayList<ArriviTRow> al_data = new ArrayList<>();
			
			if (v_res != null && !v_res.isEmpty())
				for (Hashtable<String, String> ht_temp : v_res)
				{
					ArriviTRow row = new ArriviTRow();
					
					row.setIdArrivo(Integer.parseInt(ht_temp.get("id")));
					row.setCodice(ht_temp.get("codice"));
					row.setNome(ht_temp.get("nome"));
					row.setFornitore(ht_temp.get("fornitore"));
					row.setNumLotti(ht_temp.get("num lotti"));
					
					if (ht_temp.get("peso lotto") != null)
						row.setPesoLotto(Double.toString(
								metodi.approssimaDouble(Double.parseDouble(ht_temp.get("peso lotto")), 2)));
					
					if (ht_temp.get("peso tot") != null)
						row.setTotQta(Double.toString(
								metodi.approssimaDouble(Double.parseDouble(ht_temp.get("peso tot")), 2)));
					
					row.setLotto(ht_temp.get("lotto"));
					row.setDataArrivo(ht_temp.get("data arrivo"));
					row.setNumOrdine(ht_temp.get("id ordine"));
					
					if (ht_temp.get("ddt arrivo") != null)
					{
						row.setNumBollaArrivo(ht_temp.get("ddt arrivo"));
						row.setDataBollaArrivo(ht_temp.get("ddt data arrivo"));
					}
					
					al_data.add(row);
				}
			
			return al_data;
		}
		catch (SQLException ex)
		{
			ex.printStackTrace();
			netLogger.addLogString("Errore nel metodo getListaOrdini in ArriviQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, ex, s_sql);
			
			return null;
		}
	}
	
	public static boolean updateLotto(String codice_prod, String codice_for, int id_arrivo, String old_lotto, String new_lotto)
	{
		if (!updateProdottiMagazzino(codice_prod, codice_for, old_lotto, new_lotto))
			return false;
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update_in = "UPDATE prodotti_in " +
					"SET lotto = '" + new_lotto + "' " +
					"WHERE id = " + id_arrivo;
			String sql_update_uso = "UPDATE prodotti_uso_cc " +
					"SET lotto = '" + new_lotto + "' " +
					"WHERE lotto = '" + old_lotto + "' " +
					"AND id_prodotto = '" + codice_prod + "' " +
					"AND codice_fornitore = '" + codice_for + "'";
			
			con.update(sql_update_in);
			con.update(sql_update_uso);
			
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo updateLotto in ArriviQ");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, "");
			
			return false;
		}
	}
	
	private static boolean updateProdottiMagazzino(String codice_prod, String codice_for, String old_lotto, String new_lotto)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select_mag = "SELECT * " +
					"FROM prodotti_magazzino " +
					"WHERE codice_prodotto = '" + codice_prod + "' " +
					"AND codice_fornitore = '" + codice_for + "' " +
					"AND lotto = '" + new_lotto + "'";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select_mag);
			
			if (al_res.isEmpty())
			{
				String sql_update_mag = "UPDATE prodotti_magazzino " +
						"SET lotto = '" + new_lotto + "' " +
						"WHERE lotto = '" + old_lotto + "' " +
						"AND codice_prodotto = '" + codice_prod + "' " +
						"AND codice_fornitore = '" + codice_for + "'";
				
				con.update(sql_update_mag);
			}
			else
			{
				String sql_select_mag_old_lotto = "SELECT numero_lotti " +
						"FROM prodotti_magazzino " +
						"WHERE codice_prodotto = '" + codice_prod + "' " +
						"AND codice_fornitore = '" + codice_for + "' " +
						"AND lotto = '" + old_lotto + "'";
				ArrayList<TreeMap<String, String>> al_res_old_lotto = con.getResultAlTm(sql_select_mag_old_lotto);
				int num_lotti = Integer.parseInt(al_res_old_lotto.get(0).get("numero_lotti"));
				String sql_update = "UPDATE prodotti_magazzino " +
						"SET numero_lotti = numero_lotti + " + num_lotti + " " +
						"WHERE codice_prodotto = '" + codice_prod + "' " +
						"AND codice_fornitore = '" + codice_for + "' " +
						"AND lotto = '" + new_lotto + "'";
				String sql_delete = "DELETE FROM prodotti_magazzino " +
						"WHERE codice_prodotto = '" + codice_prod + "' " +
						"AND codice_fornitore = '" + codice_for + "' " +
						"AND lotto = '" + old_lotto + "'";
				
				con.update(sql_update);
				con.update(sql_delete);
			}
			
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			netLogger.addLogString("Errore nel metodo updateLotto in updateProdottiMagazzino");
			netLogger.addExceptionLogString(LogType.SQL_EXC, e, "");
			
			return false;
		}
	}
}