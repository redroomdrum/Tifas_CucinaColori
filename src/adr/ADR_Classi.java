package adr;

/**
 *
 * @author t.bernasconi
 */
public class ADR_Classi 
{
    private Integer id = -1;
    private String numeroClasse = "";
    private String descrizione = "";

    public Integer getId()
    {
	return id;
    }

    public void setId(Integer id)
    {
	this.id = id;
    }

    public String getNumeroClasse()
    {
	return numeroClasse;
    }

    public void setNumeroClasse(String numeroClasse)
    {
	this.numeroClasse = numeroClasse;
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