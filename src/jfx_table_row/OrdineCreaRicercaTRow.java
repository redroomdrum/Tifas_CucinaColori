package jfx_table_row;

import com.sun.org.apache.xpath.internal.operations.Bool;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author t.bernasconi
 */
public class OrdineCreaRicercaTRow 
{
	private SimpleBooleanProperty checked = new SimpleBooleanProperty(false);
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
    private SimpleStringProperty fornitore = new SimpleStringProperty("");
    private SimpleBooleanProperty inUso = new SimpleBooleanProperty(false);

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
	
	public SimpleBooleanProperty getChecked()
	{
		return checked;
	}
	
	public void setChecked(SimpleBooleanProperty checked)
	{
		this.checked = checked;
	}

    public void setInUso(Boolean checked)
    {
        this.inUso.set(checked);
    }

    public Boolean getInUso()
    {
      return  this.inUso.get();
    }
}