package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class ControlloDDTSpecTRow 
{
    private SimpleStringProperty numOrdine = new SimpleStringProperty("");
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty qtaOrdine = new SimpleStringProperty("");
    private SimpleStringProperty lotto = new SimpleStringProperty("");
    private SimpleStringProperty numLotti = new SimpleStringProperty("");
    private SimpleStringProperty pesoLotto = new SimpleStringProperty("");
    private SimpleStringProperty qtaArrivata = new SimpleStringProperty("");
    private SimpleStringProperty prezzoKg = new SimpleStringProperty("");
    private SimpleStringProperty prezzoTot = new SimpleStringProperty("");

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

    public String getQtaOrdine()
    {
	return qtaOrdine.get();
    }

    public void setQtaOrdine(String qtaOrdine)
    {
	this.qtaOrdine.set(qtaOrdine);
    }

    public String getLotto()
    {
	return lotto.get();
    }

    public void setLotto(String lotto)
    {
	this.lotto.set(lotto);
    }

    public String getNumLotti()
    {
	return numLotti.get();
    }

    public void setNumLotti(String numLotti)
    {
	this.numLotti.set(numLotti);
    }

    public String getPesoLotto()
    {
	return pesoLotto.get();
    }

    public void setPesoLotto(String pesoLotto)
    {
	this.pesoLotto.set(pesoLotto);
    }

    public String getQtaArrivata()
    {
	return qtaArrivata.get();
    }

    public void setQtaArrivata(String qtaArrivata)
    {
	this.qtaArrivata.set(qtaArrivata);
    }

    public String getPrezzoKg()
    {
	return prezzoKg.get();
    }

    public void setPrezzoKg(String prezzoKg)
    {
	this.prezzoKg.set(prezzoKg);
    }

    public String getPrezzoTot()
    {
	return prezzoTot.get();
    }

    public void setPrezzoTot(String prezzoTot)
    {
	this.prezzoTot.set(prezzoTot);
    }    
}