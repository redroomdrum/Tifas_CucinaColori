package prodotti_giac_premio.beans;

import java.util.Date;
import java.util.TreeMap;

/**
 * @author t.bernasconi
 */
public class PPG_ProdottoDati
{
	private String codice = "";
	private String nome = "";
	private String fornitore = "";
	private String statoFisico = "";
	private TreeMap<Date, Double> tmGiacenzaMese = new TreeMap<>();
	
	public String getCodice()
	{
		return codice;
	}
	
	public void setCodice(String codice)
	{
		this.codice = codice;
	}
	
	public String getNome()
	{
		return nome;
	}
	
	public void setNome(String nome)
	{
		this.nome = nome;
	}
	
	public TreeMap<Date, Double> getTmGiacenzaMese()
	{
		return tmGiacenzaMese;
	}
	
	public void addGiacenza(Date d, double g)
	{
		tmGiacenzaMese.put(d, g);
	}
	
	public void addGiacenzaPolveri(Date d, Date d_prec, double g, double a)
	{
		Double giacenza_precedente = tmGiacenzaMese.get(d_prec);
		
		if (giacenza_precedente == null)
			tmGiacenzaMese.put(d, null);
		else
		{
			double giacenza = g - giacenza_precedente + a;
			
			tmGiacenzaMese.put(d, giacenza);
		}
	}
	
	public String getFornitore()
	{
		return fornitore;
	}
	
	public void setFornitore(String fornitore)
	{
		this.fornitore = fornitore;
	}
	
	public String getStatoFisico()
	{
		return statoFisico;
	}
	
	public void setStatoFisico(String statoFisico)
	{
		this.statoFisico = statoFisico;
	}
}