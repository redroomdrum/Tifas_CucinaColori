package jfx_table_row;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import metodiFX.jfx.beans.ImageColumnProperty;

/**
 *
 * @author t.bernasconi
 */
public class ProdottiZdhcTRow
{
	
	
	
	private SimpleBooleanProperty inUso = new SimpleBooleanProperty(false);
    private SimpleStringProperty codice = new SimpleStringProperty("");
    private SimpleStringProperty nome = new SimpleStringProperty("");
	private SimpleStringProperty zdhc = new SimpleStringProperty("");
	private SimpleStringProperty vincolo = new SimpleStringProperty("");
	public SimpleBooleanProperty GOTS = new SimpleBooleanProperty(false);
	public SimpleBooleanProperty GRS = new SimpleBooleanProperty(false);
	private ImageColumnProperty edit = new ImageColumnProperty();
    private String fornitore = "";
	
	public String getCodiceFornitore()
	{
		return codiceFornitore;
	}
	
	public void setCodiceFornitore(String codiceFornitore)
	{
		this.codiceFornitore = codiceFornitore;
	}
	
	private String codiceFornitore = "";

    public String getFornitore()
    {
	return fornitore;
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore = fornitore;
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
	
	public String getZdhc() 	{		return zdhc.get();	}
	
	public void setZdhc(String zdhc) 	{		this.zdhc.set(zdhc);	}
	
	public String getVincolo() 	{		return vincolo.get();	}
	
	public void setVincolo(String vincolo)	{		this.vincolo.set(vincolo);	}
	
	public SimpleBooleanProperty getUsoProperty()	{		return inUso;	}
	
	public void setInUso(SimpleBooleanProperty simpleBooleanProperty)	{					this.inUso = simpleBooleanProperty;	}
	
	public ImageColumnProperty getEdit()	{		return edit;	}
	
	public void setEdit(ImageColumnProperty edit)	{		this.edit = edit;	}
	
	public boolean getInUso()
	{
		return inUso.getValue();
	}

	public boolean isGOTS() {
		return GOTS.get();
	}

	public SimpleBooleanProperty GOTSProperty() {
		return GOTS;
	}

	public void setGOTS(boolean GOTS) {
		this.GOTS.set(GOTS);
	}

	public boolean isGRS() {
		return GRS.get();
	}

	public SimpleBooleanProperty GRSProperty() {
		return GRS;
	}

	public void setGRS(boolean GRS) {
		this.GRS.set(GRS);
	}
}