package jfx_table_row;

import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class StoricoResiTRow 
{
    private Integer id = -1;
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty fornitore = new SimpleStringProperty("");
    private SimpleStringProperty lotto = new SimpleStringProperty("");
    private SimpleStringProperty qta = new SimpleStringProperty("");
    private SimpleStringProperty dataReso = new SimpleStringProperty("");
    private SimpleStringProperty numBolla = new SimpleStringProperty("");
    private SimpleStringProperty dataBolla = new SimpleStringProperty("");
    private SimpleStringProperty motivazione = new SimpleStringProperty("");

    public Integer getId()
    {
	return id;
    }

    public String getCodice()
    {
	return codice.get();
    }

    public String getNome()
    {
	return nome.get();
    }

    public String getFornitore()
    {
	return fornitore.get();
    }

    public String getLotto()
    {
	return lotto.get();
    }

    public String getQta()
    {
	return qta.get();
    }

    public String getDataReso()
    {
	return dataReso.get();
    }

    public String getNumBolla()
    {
	return numBolla.get();
    }

    public String getDataBolla()
    {
	return dataBolla.get();
    }

    public String getMotivazione()
    {
	return motivazione.get();
    }

    public void setId(Integer id)
    {
	this.id = id;
    }

    public void setCodice(String codice)
    {
	this.codice.set(codice);
    }

    public void setNome(String nome)
    {
	this.nome.set(nome);
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore.set(fornitore);
    }

    public void setLotto(String lotto)
    {
	this.lotto.set(lotto);
    }

    public void setQta(String qta)
    {
	this.qta.set(qta);
    }

    public void setDataReso(String dataReso)
    {
	this.dataReso.set(dataReso);
    }

    public void setNumBolla(String numBolla)
    {
	this.numBolla.set(numBolla);
    }

    public void setDataBolla(String dataBolla)
    {
	this.dataBolla.set(dataBolla);
    }

    public void setMotivazione(String motivazione)
    {
	this.motivazione.set(motivazione);
    }    
}