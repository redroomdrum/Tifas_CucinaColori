package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

import java.util.ArrayList;

/**
 * @author t.bernasconi
 */
public class PPG_TableTRow
{
	private SimpleStringProperty codice = new SimpleStringProperty("");
	private SimpleStringProperty nome = new SimpleStringProperty("");
	private SimpleStringProperty lotto = new SimpleStringProperty("");
	private SimpleStringProperty gennaio = new SimpleStringProperty("");
	private SimpleStringProperty febbraio = new SimpleStringProperty("");
	private SimpleStringProperty marzo = new SimpleStringProperty("");
	private SimpleStringProperty aprile = new SimpleStringProperty("");
	private SimpleStringProperty maggio = new SimpleStringProperty("");
	private SimpleStringProperty giugno = new SimpleStringProperty("");
	private SimpleStringProperty luglio = new SimpleStringProperty("");
	private SimpleStringProperty agosto = new SimpleStringProperty("");
	private SimpleStringProperty settembre = new SimpleStringProperty("");
	private SimpleStringProperty ottobre = new SimpleStringProperty("");
	private SimpleStringProperty novembre = new SimpleStringProperty("");
	private SimpleStringProperty dicembre = new SimpleStringProperty("");
	private SimpleStringProperty totale = new SimpleStringProperty("");
	
	public String getCodice()
	{
		return codice.get();
	}
	
	public SimpleStringProperty codiceProperty()
	{
		return codice;
	}
	
	public void setCodice(String codice)
	{
		this.codice.set(codice);
	}
	
	public String getNome()
	{
		return nome.get();
	}
	
	public SimpleStringProperty nomeProperty()
	{
		return nome;
	}
	
	public void setNome(String nome)
	{
		this.nome.set(nome);
	}
	
	public String getGennaio()
	{
		return gennaio.get();
	}
	
	public SimpleStringProperty gennaioProperty()
	{
		return gennaio;
	}
	
	public void setGennaio(String gennaio)
	{
		this.gennaio.set(gennaio);
	}
	
	public String getFebbraio()
	{
		return febbraio.get();
	}
	
	public SimpleStringProperty febbraioProperty()
	{
		return febbraio;
	}
	
	public void setFebbraio(String febbraio)
	{
		this.febbraio.set(febbraio);
	}
	
	public String getMarzo()
	{
		return marzo.get();
	}
	
	public SimpleStringProperty marzoProperty()
	{
		return marzo;
	}
	
	public void setMarzo(String marzo)
	{
		this.marzo.set(marzo);
	}
	
	public String getAprile()
	{
		return aprile.get();
	}
	
	public SimpleStringProperty aprileProperty()
	{
		return aprile;
	}
	
	public void setAprile(String aprile)
	{
		this.aprile.set(aprile);
	}
	
	public String getMaggio()
	{
		return maggio.get();
	}
	
	public SimpleStringProperty maggioProperty()
	{
		return maggio;
	}
	
	public void setMaggio(String maggio)
	{
		this.maggio.set(maggio);
	}
	
	public String getGiugno()
	{
		return giugno.get();
	}
	
	public SimpleStringProperty giugnoProperty()
	{
		return giugno;
	}
	
	public void setGiugno(String giugno)
	{
		this.giugno.set(giugno);
	}
	
	public String getLuglio()
	{
		return luglio.get();
	}
	
	public SimpleStringProperty luglioProperty()
	{
		return luglio;
	}
	
	public void setLuglio(String luglio)
	{
		this.luglio.set(luglio);
	}
	
	public String getAgosto()
	{
		return agosto.get();
	}
	
	public SimpleStringProperty agostoProperty()
	{
		return agosto;
	}
	
	public void setAgosto(String agosto)
	{
		this.agosto.set(agosto);
	}
	
	public String getSettembre()
	{
		return settembre.get();
	}
	
	public SimpleStringProperty settembreProperty()
	{
		return settembre;
	}
	
	public void setSettembre(String settembre)
	{
		this.settembre.set(settembre);
	}
	
	public String getOttobre()
	{
		return ottobre.get();
	}
	
	public SimpleStringProperty ottobreProperty()
	{
		return ottobre;
	}
	
	public void setOttobre(String ottobre)
	{
		this.ottobre.set(ottobre);
	}
	
	public String getNovembre()
	{
		return novembre.get();
	}
	
	public SimpleStringProperty novembreProperty()
	{
		return novembre;
	}
	
	public void setNovembre(String novembre)
	{
		this.novembre.set(novembre);
	}
	
	public String getDicembre()
	{
		return dicembre.get();
	}
	
	public SimpleStringProperty dicembreProperty()
	{
		return dicembre;
	}
	
	public void setDicembre(String dicembre)
	{
		this.dicembre.set(dicembre);
	}
	
	public String getTotale()
	{
		return totale.get();
	}
	
	public SimpleStringProperty totaleProperty()
	{
		return totale;
	}
	
	public void setTotale(String totale)
	{
		this.totale.set(totale);
	}
	
	public ArrayList<String> getListaValoriMesi()
	{
		ArrayList<String> al_out = new ArrayList<>();
		
		al_out.add(getGennaio());
		al_out.add(getFebbraio());
		al_out.add(getMarzo());
		al_out.add(getAprile());
		al_out.add(getMaggio());
		al_out.add(getGiugno());
		al_out.add(getLuglio());
		al_out.add(getAgosto());
		al_out.add(getSettembre());
		al_out.add(getOttobre());
		al_out.add(getNovembre());
		al_out.add(getDicembre());
		
		return al_out;
	}
	
	public String getLotto()
	{
		return lotto.get();
	}
	
	public SimpleStringProperty lottoProperty()
	{
		return lotto;
	}
	
	public void setLotto(String lotto)
	{
		this.lotto.set(lotto);
	}
}