package jfx_table_row;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class FrasiRischioInsertTRow 
{
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nota = new SimpleStringProperty("");
    private SimpleBooleanProperty sel = new SimpleBooleanProperty(false);

    public String getCodice()
    {
	return codice.get();
    }

    public void setCodice(String codice)
    {
	this.codice.set(codice);
    }

    public String getNota()
    {
	return nota.get();
    }

    public void setNota(String nota)
    {
	this.nota.set(nota);
    }

    public SimpleBooleanProperty getSel()
    {
	return sel;
    }

    public void setSel(SimpleBooleanProperty sel)
    {
	this.sel = sel;
    }

    @Override
    public String toString()
    {
	return "FrasiRischioInsertTRow{" + "codice=" + codice + ", sel=" + sel + '}';
    }
}