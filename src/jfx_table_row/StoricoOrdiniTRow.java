package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class StoricoOrdiniTRow 
{
    private SimpleStringProperty numOrdine = new SimpleStringProperty("");
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty fornitore = new SimpleStringProperty("");
    private SimpleStringProperty qtaOrdine = new SimpleStringProperty("");
    private SimpleStringProperty qtaArrivata = new SimpleStringProperty("");
    private SimpleStringProperty dataOrdine = new SimpleStringProperty("");

    public String getNumOrdine()
    {
	return numOrdine.get();
    }

    public void setNumOrdine(String numOrdine)
    {
	this.numOrdine.set(numOrdine);
    }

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

    public String getQtaOrdine()
    {
	return qtaOrdine.get();
    }

    public void setQtaOrdine(String qtaOrdine)
    {
	this.qtaOrdine.set(qtaOrdine);
    }

    public String getQtaArrivata()
    {
	return qtaArrivata.get();
    }

    public void setQtaArrivata(String qtaArrivata)
    {
	this.qtaArrivata.set(qtaArrivata);
    }

    public String getDataOrdine()
    {
	return dataOrdine.get();
    }

    public void setDataOrdine(String dataOrdine)
    {
	this.dataOrdine.set(dataOrdine);
    }
}