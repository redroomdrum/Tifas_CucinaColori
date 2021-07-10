package arrivi;

import arrivi.beans.InserimentoArriviData;
import arrivi.beans.InserimentoArriviProdotto;
import device.utils.CustomLogger;
import fornitore.beans.Fornitore;
import metodiFX.login.singleton.UserSing;
import metodiFX.utils.DateFunction;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

import java.sql.SQLException;
import java.text.ParseException;
import java.util.*;

public class InserimentoArriviQuery
{
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final Metodi metodi = new Metodi();
	
	public TreeMap<Integer, InserimentoArriviData> getListaOrdiniAperti(Fornitore fornitore)
	{
		//TODO: modificare per problema sul controllo delle qta ordinate con quelle arrivate (ordine 4816)
		TreeMap<Integer, InserimentoArriviData> tm_ordini = new TreeMap<>(Collections.reverseOrder());
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT  po.id, po.id_prodotto, ap.nome, f.nome, "
					+ " po.data_ordine, po.qta_ordine, "
					+ " SUM(pi.numero_lotti * pi.peso_lotto) "
					+ " FROM prodotti_ordine po "
					+ " LEFT JOIN prodotti_in pi "
					+ " ON pi.codice_prodotto = po.id_prodotto "
					+ " AND po.id = pi.id_ordine "
					+ " AND pi.codice_fornitore = po.codice_fornitore "
					+ " INNER JOIN archivio_prodotti ap ON ap.codice = po.id_prodotto "
					+ " INNER JOIN archivio_prodotti2fornitore ap2f ON ap2f.codice_prodotto = ap.codice "
					+ " AND ap2f.codice_fornitore = po.codice_fornitore "
					+ " INNER JOIN fornitore f  ON ap2f.codice_fornitore = f.codice "
					+ " WHERE po.stato = 't' "
					+ " AND po.codice_fornitore = '" + fornitore.getCodice() + "' "
					+ " AND po.attivo = 't' "
					+ " GROUP BY po.id, po.id_prodotto,po.qta_ordine,po.qta_arrivo,  "
					+ " ap.nome,po.data_ordine,f.nome"
					+ " HAVING SUM(pi.numero_lotti * pi.peso_lotto) IS NULL OR "
					+ " SUM(pi.numero_lotti * pi.peso_lotto) <> po.qta_ordine "
					+ " ORDER BY po.id DESC";
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			if (v_res != null && !v_res.isEmpty())
				for (Hashtable<String, String> ht_res : v_res)
				{
					int id_ordine = Integer.parseInt(ht_res.get("po.id"));
					double d_qta_ordine = metodi.approssimaDouble(Double.parseDouble(ht_res.get("po.qta_ordine").replace(",", ".")), 2);
					double d_qta_arrivata = metodi.approssimaDouble(Double.parseDouble(ht_res.get("SUM(pi.numero_lotti * pi.peso_lotto)").replace(",", ".")), 2);
					
					if (d_qta_ordine == d_qta_arrivata)
						continue;
					
					InserimentoArriviData ordiniData = tm_ordini.getOrDefault(id_ordine, new InserimentoArriviData());
					
					ordiniData.setIdOrdine(id_ordine);
					ordiniData.setDataOrdine(dateFunction.string2LocalDate(ht_res.get("po.data_ordine")));
					
					InserimentoArriviProdotto ordiniProdotto = new InserimentoArriviProdotto();
					
					ordiniProdotto.setCodice(ht_res.get("po.id_prodotto"));
					ordiniProdotto.setNome(ht_res.get("ap.nome"));
					ordiniProdotto.setFornitore(fornitore);
					ordiniProdotto.setQtaOrdinata(d_qta_ordine);
					
					if (ht_res.get("SUM(pi.numero_lotti * pi.peso_lotto)") != null)
						ordiniProdotto.setQtaArrivata(d_qta_arrivata);
					
					ordiniData.addProdotto(ordiniProdotto);
					
					tm_ordini.put(id_ordine, ordiniData);
				}
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getListaOrdiniAperti in InserimentoArriviQuery");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
		}
		
		return tm_ordini;
	}
	
	public Integer insertProdottiArrivo(String ddt, String data_ddt, String data_arrivo,
										String codice_fornitore, String rif_fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			TreeMap<String, String> tm_insert = new TreeMap<>();
			
			tm_insert.put("ddt_numero", ddt);
			tm_insert.put("ddt_data", data_ddt);
			tm_insert.put("data_arrivo", data_arrivo);
			tm_insert.put("codice_fornitore", codice_fornitore);
			tm_insert.put("utente_inserimento", UserSing.getInstance(false, "").getUtenteLoggato().getUsername());

			if (tm_insert.isEmpty() == false)
				tm_insert.put("rif_fornitore", rif_fornitore);

			int id_arrivo = con.insertAlSequence(tm_insert, "prodotti_arrivo", "prodotti_arrivo_id_seq");
			
			con.close();
			
			return id_arrivo;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo insertProdottiArrivo in InserimentoArriviQuery");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return null;
		}
		catch (ParseException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo insertProdottiArrivo in InserimentoArriviQuery");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLParseExceptionLog(e,"");
			
			return null;
		}
	}
	
	public boolean insertProdottiIn(ArrayList<TreeMap<String, String>> al_row)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			
			con.insertAl(al_row, "prodotti_in");
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo insertProdottiIn in InserimentoArriviQuery");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}
	
	public String getPrezzo(String codice_prodotto, String codice_fornitore, String data_arrivo)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT prezzo "
					+ "FROM archivio_prezzi "
					+ "WHERE codice = '" + codice_prodotto + "' "
					+ "AND codice_fornitore = '" + codice_fornitore + "' "
					+ "AND data <= '" + data_arrivo + "' "
					+ "ORDER BY data DESC";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				return al_res.get(0).get("prezzo");
			
			return null;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getPrezzo in InserimentoArriviQuery");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return null;
		}
	}
	
	public boolean updateQtaOrdine(int id_ordine, double new_qta, String codice_prodotto, String codice_fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update = "UPDATE prodotti_ordine "
					+ "SET qta_ordine = " + metodi.approssimaDouble(new_qta, 2) + " "
					+ "WHERE id = " + id_ordine + " "
					+ "AND id_prodotto = '" + codice_prodotto + "' "
					+ "AND codice_fornitore = '" + codice_fornitore + "'";
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo updateQtaOrdine in InserimentoArriviQuery");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}
	
	public Double getQtaOrdine(int id_ordine, String codice_prodotto, String codice_fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT SUM(numero_lotti * peso_lotto) "
					+ "FROM prodotti_in "
					+ "WHERE id_ordine = " + id_ordine + " "
					+ "AND codice_prodotto = '" + codice_prodotto + "' "
					+ "AND codice_fornitore = '" + codice_fornitore + "'";
			Vector<Hashtable<String, String>> v_res = con.getResult(sql_select);
			
			con.close();
			
			if (v_res == null || v_res.isEmpty())
				return null;
			
			Hashtable<String, String> ht_res = v_res.get(0);
			
			if (ht_res.get("SUM(numero_lotti * peso_lotto)") == null || ht_res.get("SUM(numero_lotti * peso_lotto)").isEmpty())
				return null;
			
			return metodi.approssimaDouble(
					Double.parseDouble(ht_res.get("SUM(numero_lotti * peso_lotto)").replace(",", ".")), 2);
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addLogString("Errore nel metodo getQtaOrdine in InserimentoArriviQuery");
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return null;
		}
	}
}
