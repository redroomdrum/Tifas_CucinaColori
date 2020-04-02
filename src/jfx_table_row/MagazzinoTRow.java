package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class MagazzinoTRow 
{
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty fornitore = new SimpleStringProperty("");
    private SimpleStringProperty giacAttuale = new SimpleStringProperty("");
    private SimpleStringProperty scortaMin = new SimpleStringProperty("");
    private SimpleStringProperty consMedioMensile = new SimpleStringProperty("");

    public String getCodice()
    {
	return codice.get();
    }

    public void setCodice(String codice)
    {
	this.codice.set(codice);
    }

    public String getNome()
    {
	return nome.get();
    }

    public void setNome(String nome)
    {
	this.nome.set(nome);
    }

    public String getFornitore()
    {
	return fornitore.get();
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore.set(fornitore);
    }

    public String getGiacAttuale()
    {
	return giacAttuale.get();
    }

    public void setGiacAttuale(String giacAttuale)
    {
	this.giacAttuale.set(giacAttuale);
    }

    public String getScortaMin()
    {
	return scortaMin.get();
    }

    public void setScortaMin(String scortaMin)
    {
	this.scortaMin.set(scortaMin);
    }

    public String getConsMedioMensile()
    {
	return consMedioMensile.get();
    }

    public void setConsMedioMensile(String consMedioMensile)
    {
	this.consMedioMensile.set(consMedioMensile);
    }
}