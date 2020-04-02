package jfx_table_row;

import java.util.ArrayList;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class PPG_TableTRow 
{
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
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

    public String getNome()
    {
	return nome.get();
    }

    public String getGennaio()
    {
	return gennaio.get();
    }

    public String getFebbraio()
    {
	return febbraio.get();
    }

    public String getMarzo()
    {
	return marzo.get();
    }

    public String getAprile()
    {
	return aprile.get();
    }

    public String getMaggio()
    {
	return maggio.get();
    }

    public String getGiugno()
    {
	return giugno.get();
    }

    public String getLuglio()
    {
	return luglio.get();
    }

    public String getAgosto()
    {
	return agosto.get();
    }

    public String getSettembre()
    {
	return settembre.get();
    }

    public String getOttobre()
    {
	return ottobre.get();
    }

    public String getNovembre()
    {
	return novembre.get();
    }

    public String getDicembre()
    {
	return dicembre.get();
    }

    public String getTotale()
    {
	return totale.get();
    }

    public void setCodice(String codice)
    {
	this.codice.set(codice);
    }

    public void setNome(String nome)
    {
	this.nome.set(nome);
    }

    public void setGennaio(String gennaio)
    {
	this.gennaio.set(gennaio);
    }

    public void setFebbraio(String febbraio)
    {
	this.febbraio.set(febbraio);
    }

    public void setMarzo(String marzo)
    {
	this.marzo.set(marzo);
    }

    public void setAprile(String aprile)
    {
	this.aprile.set(aprile);
    }

    public void setMaggio(String maggio)
    {
	this.maggio.set(maggio);
    }

    public void setGiugno(String giugno)
    {
	this.giugno.set(giugno);
    }

    public void setLuglio(String luglio)
    {
	this.luglio.set(luglio);
    }

    public void setAgosto(String agosto)
    {
	this.agosto.set(agosto);
    }

    public void setSettembre(String settembre)
    {
	this.settembre.set(settembre);
    }

    public void setOttobre(String ottobre)
    {
	this.ottobre.set(ottobre);
    }

    public void setNovembre(String novembre)
    {
	this.novembre.set(novembre);
    }

    public void setDicembre(String dicembre)
    {
	this.dicembre.set(dicembre);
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
}