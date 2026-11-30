package laboratorio;

import my.metodi.ConnessionePG;
import my.metodi.SwitchDB;
import network.NetLogger;
import network.beans.LogType;
import sing.beans.AP_Codifica;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.TreeMap;

public class LAB_UtenteSing
{
	
	private static laboratorio.LAB_UtenteSing instance = null;
	private final String dbLab = SwitchDB.getIstance().getDbLab();
	

	
	private boolean isResponsabile = false;
	
	private LAB_UtenteSing(String u)
	{
		getDati(u);
	}
	
	public static laboratorio.LAB_UtenteSing getInstance(boolean reload, String u)
	{
		if (instance == null || reload)
			instance = new laboratorio.LAB_UtenteSing(u);
		
		return instance;
	}
	
	public void getDati(String u)
	{
		isResponsabile = false;
		try
		{
			ConnessionePG con = new ConnessionePG(dbLab);
			String s_sql = "SELECT nome_utente,cognome,nome,livello_accesso, "
					+ " accesso_inserimento_campioni  "
					+ " FROM utente  "
					+ " WHERE nome_utente = '" + u + "' ";
			ArrayList<TreeMap<String, String>> al_res = con.getResultAlTm(s_sql);
			con.close();
			if (al_res != null && !al_res.isEmpty())
				for (TreeMap<String, String> tm_res : al_res)
				{
					String livello_accesso = tm_res.get("livello_accesso");
					if(livello_accesso != null){
						if(livello_accesso.contains("responsabile")){
							this.isResponsabile = true;
						}
					}
				}
			
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
	}
	
	public boolean isResponsabile()
	{
		return isResponsabile;
	}
	
	public void setResponsabile(boolean responsabile)
	{
		isResponsabile = responsabile;
	}

	
}

