package sing;

import device.utils.CustomLogger;
import metodiFX.utils.DateFunction;
import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import prodotti_giac_premio.beans.PPG_ProdottoApertura;
import sing.beans.PCC_Data;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeMap;

public class ProdottiUsoCCSing
{
	private static ProdottiUsoCCSing instance = null;
	private final LocalDateTime lastUpdate;
	private final String dbTifas = SwitchDB.getIstance().getDbTifas();
	private final DateFunction dateFunction = DateFunction.getInstance();
	private ArrayList<PCC_Data> al_dati = new ArrayList<>();
	
	private ProdottiUsoCCSing()
	{
		lastUpdate = LocalDateTime.now();
		loadDati();
	}
	
	public static ProdottiUsoCCSing getInstance(boolean reload)
	{
		if (instance == null || reload)
			instance = new ProdottiUsoCCSing();
		
		return instance;
	}
	
	private void loadDati()
	{
		al_dati = new ArrayList<>();
		
		try
		{
			ConnessionePG con = new ConnessionePG(dbTifas);
			String sql_select = "SELECT * " +
					"FROM prodotti_uso_cc " +
					"WHERE 1 = 1 " +
					"ORDER BY id_prodotto, codice_fornitore, data_inserimento";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(sql_select);
			
			con.close();
			
			if (al_res != null && !al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
				{
					PCC_Data pccData = new PCC_Data();
					
					pccData.setCodiceProdotto(tm_res.get("id_prodotto"));
					pccData.setLotto(tm_res.get("lotto"));
					pccData.setPesoLotto(Double.parseDouble(tm_res.get("peso_lotto")));
					
					String data_inserimento = tm_res.get("data_inserimento");
					String pattern = "yyyy-MM-dd HH:mm:ss";
					
					if (data_inserimento.contains("."))
					{
						pattern = "yyyy-MM-dd HH:mm:ss.";
						
						for (int i = 0; i < data_inserimento.split("\\.")[1].length(); i++)
							pattern += "S";
					}
					
					pccData.setDataInserimento(dateFunction.string2LocalDateTime(data_inserimento, pattern));
					pccData.setCollocazione(tm_res.get("collocazione"));
					
					if (tm_res.get("data_fine") != null && !tm_res.get("data_fine").isEmpty())
					{
						String data_fine = tm_res.get("data_fine");
						pattern = "yyyy-MM-dd HH:mm:ss";
						
						if (data_fine.contains("."))
						{
							pattern = "yyyy-MM-dd HH:mm:ss.";
							
							for (int i = 0; i < data_fine.split("\\.")[1].length(); i++)
								pattern += "S";
						}
						
						pccData.setDataFine(dateFunction.string2LocalDateTime(data_fine, pattern));
					}
					
					pccData.setCodiceFornitore(tm_res.get("codice_fornitore"));
					
					al_dati.add(pccData);
				}
		}
		catch (SQLException e)
		{
			e.printStackTrace();
			CustomLogger.getInstance("CucinaColoriGestione").addSQLExceptionLog(e,"");
		}
	}
	
	public boolean isLottoProdottoAperto(String codice_prodotto, String codice_fornitore, String collocazione)
	{
		for (PCC_Data pccData : al_dati)
			if (pccData.getCodiceProdotto().equals(codice_prodotto) &&
					pccData.getCodiceFornitore().equals(codice_fornitore) &&
					pccData.getCollocazione().equals(collocazione) &&
					pccData.getDataFine() == null)
				return true;
		
		return false;
	}
	
	public LocalDateTime getLastUpdate()
	{
		return lastUpdate;
	}
	
	public ArrayList<PCC_Data> getUsoCCFiltered(String codice_prodotto, String codice_fornitore)
	{
		ArrayList<PCC_Data> al_out = new ArrayList<>();
		
		for (PCC_Data data : al_dati)
			if (data.getCodiceProdotto().equals(codice_prodotto) &&
					data.getCodiceFornitore().equals(codice_fornitore))
				al_out.add(data);
			
		al_out.sort(Comparator.comparing(PCC_Data::getDataInserimento));
		
		return al_out;
	}
	
	public PPG_ProdottoApertura getScatoleAperteProd(String codice_prodotto, String codice_fornitore,
	                                                 String max_ts, LocalDateTime current_ts)
	{
		ArrayList<PCC_Data> al_prod_filter = getUsoCCFiltered(codice_prodotto, codice_fornitore);
		LocalDateTime ld_max_ts = dateFunction.string2LocalDateTime(max_ts, "yyyy-MM-dd HH:mm:ss");
		PPG_ProdottoApertura out = new PPG_ProdottoApertura();
		double sum_qta = 0d;
		
		out.setCodiceProdotto(codice_prodotto);
		out.setCodiceFornitore(codice_fornitore);
		
		for (PCC_Data data : al_prod_filter)
			if ((data.getDataInserimento().equals(ld_max_ts) || data.getDataInserimento().isAfter(ld_max_ts)) &&
					(data.getDataInserimento().equals(current_ts) || data.getDataInserimento().isBefore(current_ts)))
				sum_qta += data.getPesoLotto();
			
		out.setQta(sum_qta);
				
		return out;
	}
}