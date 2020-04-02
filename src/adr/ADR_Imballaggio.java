package adr;

/**
 *
 * @author t.bernasconi
 */
public class ADR_Imballaggio 
{
    private Integer id = -1;
    private String descrizione = "";

    public Integer getId()
    {
	return id;
    }

    public void setId(Integer id)
    {
	this.id = id;
    }

    public String getDescrizione()
    {
	return descrizione;
    }

    public void setDescrizione(String descrizione)
    {
	this.descrizione = descrizione;
    }
}