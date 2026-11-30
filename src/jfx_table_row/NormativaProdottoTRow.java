package jfx_table_row;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class NormativaProdottoTRow 
{
	private Integer idNormativa = null;
	private boolean attiva = true;
    private SimpleStringProperty normativa = new SimpleStringProperty("");
    private SimpleStringProperty anno = new SimpleStringProperty("");
    private SimpleStringProperty versione = new SimpleStringProperty("");
    private SimpleStringProperty classe = new SimpleStringProperty("");
    private SimpleStringProperty conformita = new SimpleStringProperty("");
    private SimpleStringProperty commenti = new SimpleStringProperty("");
    private SimpleBooleanProperty check = new SimpleBooleanProperty(false);
    private SimpleStringProperty sap_codice = new SimpleStringProperty("");

    public Boolean getCheck()
    {
        return check.get();
    }

    public void setCheck(Boolean normativa)
    {
        this.check.set(normativa);
    }


    public String getNormativa()
    {
	return normativa.get();
    }

    public void setNormativa(String normativa)
    {
	this.normativa.set(normativa);
    }

    public String getAnno()
    {
	return anno.get();
    }

    public void setAnno(String anno)
    {
	this.anno.set(anno);
    }

    public String getVersione()
    {
	return versione.get();
    }

    public void setVersione(String versione)
    {
	this.versione.set(versione);
    }

    public String getClasse()
    {
	return classe.get();
    }

    public void setClasse(String classe)
    {
	this.classe.set(classe);
    }

    public String getConformita()
    {
	return conformita.get();
    }

    public void setConformita(String conformita)
    {
	this.conformita.set(conformita);
    }

    public String getCommenti()
    {
	return commenti.get();
    }

    public void setCommenti(String commenti)
    {
	this.commenti.set(commenti);
    }
	
	public Integer getIdNormativa()
	{
		return idNormativa;
	}
	
	public void setIdNormativa(Integer idNormativa)
	{
		this.idNormativa = idNormativa;
	}
	
	public boolean isAttiva()
	{
		return attiva;
	}
	
	public void setAttiva(boolean attiva)
	{
		this.attiva = attiva;
	}

    public String getSap_codice() {
        return sap_codice.get();
    }

    public SimpleStringProperty sap_codiceProperty() {
        return sap_codice;
    }

    public void setSap_codice(String sap_codice) {
        this.sap_codice.set(sap_codice);
    }
}