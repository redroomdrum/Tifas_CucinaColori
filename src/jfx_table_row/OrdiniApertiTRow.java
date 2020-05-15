package jfx_table_row;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

public class OrdiniApertiTRow
{
    private int idOrdine = -1;
    private double qtaArrivataI = -1;
    private SimpleStringProperty numeroOrdine = new SimpleStringProperty("");
    private SimpleStringProperty dataOrdine = new SimpleStringProperty("");
    private SimpleStringProperty codiceProdotto = new SimpleStringProperty("");
    private SimpleStringProperty nomeProdotto = new SimpleStringProperty("");
    private SimpleStringProperty qtaOrdinata = new SimpleStringProperty("");
    private SimpleStringProperty qtaArrivata = new SimpleStringProperty("");
    private SimpleBooleanProperty aggiorna = new SimpleBooleanProperty(false);

    public int getIdOrdine()
    {
	return idOrdine;
    }

    public void setIdOrdine(int idOrdine)
    {
	this.idOrdine = idOrdine;
    }

    public double getQtaArrivataI()
    {
	return qtaArrivataI;
    }

    public void setQtaArrivataI(double qtaArrivataI)
    {
	this.qtaArrivataI = qtaArrivataI;
    }

    public String getDataOrdine()
    {
	return dataOrdine.get();
    }

    public void setDataOrdine(String dataOrdine)
    {
	this.dataOrdine.set(dataOrdine);
    }

    public String getNumeroOrdine()
    {
	return numeroOrdine.get();
    }

    public void setNumeroOrdine(String numeroOrdine)
    {
	this.numeroOrdine.set(numeroOrdine);
    }

    public String getCodiceProdotto()
    {
	return codiceProdotto.get();
    }

    public void setCodiceProdotto(String codiceProdotto)
    {
	this.codiceProdotto.set(codiceProdotto);
    }

    public String getNomeProdotto()
    {
	return nomeProdotto.get();
    }

    public void setNomeProdotto(String nomeProdotto)
    {
	this.nomeProdotto.set(nomeProdotto);
    }

    public String getQtaOrdinata()
    {
	return qtaOrdinata.get();
    }

    public void setQtaOrdinata(String qtaOrdinata)
    {
	this.qtaOrdinata.set(qtaOrdinata);
    }

    public String getQtaArrivata()
    {
	return qtaArrivata.get();
    }

    public void setQtaArrivata(String qtaArrivata)
    {
	this.qtaArrivata.set(qtaArrivata);
    }

    public SimpleBooleanProperty getAggiorna()
    {
	return aggiorna;
    }

    public void setAggiorna(SimpleBooleanProperty aggiorna)
    {
	this.aggiorna = aggiorna;
    }    
}
