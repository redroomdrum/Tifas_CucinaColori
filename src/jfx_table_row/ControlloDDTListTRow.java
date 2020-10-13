package jfx_table_row;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class ControlloDDTListTRow 
{
    private int idDDT = -1;
    private SimpleStringProperty fornitore = new SimpleStringProperty("");
    private SimpleStringProperty numeroDDT = new SimpleStringProperty("");
    private SimpleStringProperty rifEsterno = new SimpleStringProperty("");
    private SimpleStringProperty dataDDT = new SimpleStringProperty("");
    private SimpleStringProperty dataArrivo = new SimpleStringProperty("");
    private SimpleBooleanProperty controllato = new SimpleBooleanProperty(false);

    public int getIdDDT()
    {
	return idDDT;
    }

    public void setIdDDT(int idDDT)
    {
	this.idDDT = idDDT;
    }
    
    public String getFornitore()
    {
	return fornitore.get();
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore.set(fornitore);
    }

    public String getNumeroDDT()
    {
	return numeroDDT.get();
    }

    public void setNumeroDDT(String numeroDDT)
    {
	this.numeroDDT.set(numeroDDT);
    }

    public String getDataDDT()
    {
	return dataDDT.get();
    }

    public void setDataDDT(String dataDDT)
    {
	this.dataDDT.set(dataDDT);
    }

    public String getDataArrivo()
    {
	return dataArrivo.get();
    }

    public void setDataArrivo(String dataArrivo)
    {
	this.dataArrivo.set(dataArrivo);
    }

    public SimpleBooleanProperty getControllato()
    {
	return controllato;
    }

    public void setControllato(SimpleBooleanProperty controllato)
    {
	this.controllato = controllato;
    }

    public String getRifEsterno() {
        return rifEsterno.get();
    }

    public SimpleStringProperty rifEsternoProperty() {
        return rifEsterno;
    }

    public void setRifEsterno(String rifEsterno) {
        this.rifEsterno.set(rifEsterno);
    }
}