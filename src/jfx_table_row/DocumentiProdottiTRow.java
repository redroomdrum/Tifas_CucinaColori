package jfx_table_row;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class DocumentiProdottiTRow 
{
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty fornitore = new SimpleStringProperty("");
    private SimpleStringProperty tipo = new SimpleStringProperty("");
    private SimpleStringProperty verMSDS = new SimpleStringProperty("");
    private SimpleStringProperty dataMSDS = new SimpleStringProperty("");
    private SimpleBooleanProperty msdsPresente = new SimpleBooleanProperty(false);
    private SimpleBooleanProperty stPresente = new SimpleBooleanProperty(false);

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

    public String getTipo()
    {
	return tipo.get();
    }

    public void setTipo(String tipo)
    {
	this.tipo.set(tipo);
    }

    public String getVerMSDS()
    {
	return verMSDS.get();
    }

    public void setVerMSDS(String verMSDS)
    {
	this.verMSDS.set(verMSDS);
    }

    public String getDataMSDS()
    {
	return dataMSDS.get();
    }

    public void setDataMSDS(String dataMSDS)
    {
	this.dataMSDS.set(dataMSDS);
    }

    public SimpleBooleanProperty getMsdsPresente()
    {
	return msdsPresente;
    }

    public void setMsdsPresente(SimpleBooleanProperty msdsPresente)
    {
	this.msdsPresente = msdsPresente;
    }

    public SimpleBooleanProperty getStPresente()
    {
	return stPresente;
    }

    public void setStPresente(SimpleBooleanProperty stPresente)
    {
	this.stPresente = stPresente;
    }
}