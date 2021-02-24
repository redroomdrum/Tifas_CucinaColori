package sing;

import arrivi.beans.ControlloDDTDati;
import arrivi.beans.ControlloDDTOrdine;
import device.utils.CustomLogger;
import metodiFX.utils.DateFunction;
import my.metodi.ConnessionePG;
import my.metodi.Metodi;
import my.metodi.SwitchDB;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class ControlloDDTSing
{
	private static ControlloDDTSing instance = null;
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final Metodi metodi = new Metodi();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private final ArrayList<ControlloDDTDati> al_ddt;
	private final FornitoreSing fornitoreSing = FornitoreSing.getInstance(false);
	
	private ControlloDDTSing()
	{
		al_ddt = new ArrayList<>();
		loadDatiDDT();
	}
	
	public static ControlloDDTSing getInstance(boolean reload)
	{
		if (instance == null || reload)
			instance = new ControlloDDTSing();
		
		return instance;
	}
	
	public ArrayList<ControlloDDTDati> getListaDDT()
	{
		return al_ddt;
	}
	
	private void loadDatiDDT()
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT pa.ddt_numero, pa.ddt_data, pa.ts_inserimento, pa.data_arrivo, pa.rif_fornitore, "
					+ "pa.codice_fornitore, pa.id, pa.check_fattura, pa.utente_inserimento, po.id, "
					+ "po.data_ordine, po.qta_ordine, pi.codice_prodotto, ap.nome, pi.lotto, pi.numero_lotti, "
					+ "pi.peso_lotto, pi.prezzo, pi.id "
					+ "FROM prodotti_arrivo pa, prodotti_ordine po, prodotti_in pi, archivio_prodotti ap, "
					+ "archivio_prodotti2fornitore ap2f, fornitore f "
					+ "WHERE pa.id = pi.id_arrivo "
					+ "AND pa.codice_fornitore = pi.codice_fornitore "
					+ "AND pi.codice_prodotto = po.id_prodotto "
					+ "AND pi.codice_fornitore = po.codice_fornitore "
					+ "AND pi.id_ordine = po.id "
					+ "AND pi.codice_prodotto = ap.codice "
					+ "AND ap.codice = ap2f.codice_prodotto "
					+ "AND ap2f.codice_fornitore = f.codice "
					+ "AND pi.codice_prodotto = ap2f.codice_prodotto "
					+ "AND pi.codice_fornitore = ap2f.codice_fornitore "
					+ "AND pa.codice_fornitore = ap2f.codice_fornitore "
					+ "ORDER BY f.nome, pa.ddt_data, pa.ddt_numero";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			TreeMap<Integer, ControlloDDTDati> tm_temp = new TreeMap<>();
			TreeMap<Integer, Integer> tm_ordine = new TreeMap<>();
			int i = 0;
			
			for (TreeMap<String, String> tm_res : al_res)
			{
				int id_arrivo = Integer.parseInt(tm_res.get("pa.id"));
				ControlloDDTDati ddt = tm_temp.get(id_arrivo);
				
				if (ddt == null)
				{
					ddt = new ControlloDDTDati();
					ddt.setChecked(tm_res.get("pa.check_fattura").equals("t"));
					ddt.setDataArrivo(dateFunction.string2LocalDate(tm_res.get("pa.data_arrivo")));
					ddt.setDdtData(dateFunction.string2LocalDate(tm_res.get("pa.ddt_data")));
					ddt.setDdtNumero(tm_res.get("pa.ddt_numero"));
					ddt.setFornitore(fornitoreSing.getFornitoreByCodice(tm_res.get("pa.codice_fornitore")));
					ddt.setId(id_arrivo);
					ddt.setTsInserimento(dateFunction.string2LocalDateTime(tm_res.get("pa.ts_inserimento").split("\\.")[0], "yyyy-MM-dd HH:mm:ss"));
					ddt.setUtenteInserimento(tm_res.get("pa.utente_inserimento"));
					ddt.setRifFornitore(tm_res.get("pa.rif_fornitore"));
				}
				
				ControlloDDTOrdine cddt = new ControlloDDTOrdine();
				
				cddt.setCodice(tm_res.get("pi.codice_prodotto"));
				cddt.setDataOrdine(dateFunction.string2LocalDate(tm_res.get("po.data_ordine")));
				cddt.setIdOrdine(Integer.parseInt(tm_res.get("po.id")));
				cddt.setLotto(tm_res.get("pi.lotto"));
				cddt.setNome(tm_res.get("ap.nome"));
				cddt.setNumeroLotti(Integer.parseInt(tm_res.get("pi.numero_lotti")));
				cddt.setPesoLotto(metodi.approssimaDouble(
						Double.parseDouble(tm_res.get("pi.peso_lotto").replace(",", ".")), 2));
				cddt.setQtaOrdinata(metodi.approssimaDouble(
						Double.parseDouble(tm_res.get("po.qta_ordine").replace(",", ".")), 2));
				cddt.setIdProdottiIn(Integer.parseInt(tm_res.get("pi.id")));
				
				if (tm_res.get("pi.prezzo") != null)
					cddt.setPrezzo(Double.parseDouble(tm_res.get("pi.prezzo").replace(",", ".")));
				
				ddt.addOrdineData(cddt);
				
				tm_temp.put(id_arrivo, ddt);
				
				if (!tm_ordine.containsValue(id_arrivo))
					tm_ordine.put(i, id_arrivo);
				
				i++;
			}
			
			for (Map.Entry<Integer, Integer> entry : tm_ordine.entrySet())
			{
				ControlloDDTDati cddt = tm_temp.get(entry.getValue());
				
				cddt.sortListaDatiOrdini();
				
				al_ddt.add(cddt);
			}
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
		}
	}
	
	public ControlloDDTDati getDDTById(int id)
	{
		for (ControlloDDTDati cddt : al_ddt)
			if (cddt.getId() == id)
				return cddt;
		
		return null;
	}
	
	public boolean updateControllo(int idArrivo, String check_fattura_val)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update = "UPDATE prodotti_arrivo "
					+ "SET check_fattura = '" + check_fattura_val + "' "
					+ "WHERE id = " + idArrivo;
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}
	
	/*public boolean changeQtaOrdinata(String codice, String fornitore, String id_ordine, String new_qta, String id_arrivo)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update = "UPDATE prodotti_ordine "
					+ "SET qta_ordinata = " + metodi.approssima(Double.parseDouble(new_qta), 2) + " "
					+ "WHERE id = " + id_ordine + " "
					+ "AND id_prodotto = '" + codice + "' "
					+ "AND codice_fornitore = '" + fornitore + "' "
					+ "AND id_arrivo = " + id_arrivo;
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}*/
	
	public boolean insertArchivioPrezzi(String codice, String prezzo, String data, String fornitore)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			ArrayList<TreeMap<String, String>> al_row = new ArrayList<>();
			TreeMap<String, String> tm_row = new TreeMap<>();
			
			tm_row.put("codice", codice);
			tm_row.put("prezzo", prezzo);
			tm_row.put("data", data);
			tm_row.put("codice_fornitore", fornitore);
			
			al_row.add(tm_row);
			
			con.insertAl(al_row, "archivio_prezzi");
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}
	
	public boolean updatePrezzoProdottiIn(String codice, String fornitore, String prezzo, String id_ddt, String lotto, String old_prezzo)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update = "UPDATE prodotti_in "
					+ "SET prezzo = " + prezzo + " "
					+ "WHERE codice_prodotto = '" + codice + "' "
					+ "AND codice_fornitore = '" + fornitore + "' "
					+ "AND id_arrivo = " + id_ddt + " "
					+ "AND lotto = '" + lotto + "' ";
			
			if (old_prezzo != null && !old_prezzo.isEmpty())
				sql_update += "AND prezzo = " + old_prezzo;
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}
	
	public boolean updateDatiDDT(int id_ddt, String new_ddt_num, String new_ddt_data, String new_data_arrivo)
	{
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_update = "UPDATE prodotti_arrivo "
					+ "SET ddt_numero = '" + new_ddt_num + "', ddt_data = '" + new_ddt_data + "', "
					+ "data_arrivo = '" + new_data_arrivo + "' "
					+ "WHERE id = " + id_ddt;
			
			con.update(sql_update);
			con.close();
			
			return true;
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
			
			return false;
		}
	}
}