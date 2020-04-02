package adr;

/**
 *
 * @author t.bernasconi
 */
public class ADR_Trasporto 
{
    private Integer id = -1;
    private int numeroCategoria = -1;
    private String descrizione = "";

    public Integer getId()
    {
	return id;
    }

    public void setId(Integer id)
    {
	this.id = id;
    }

    public int getNumeroCategoria()
    {
	return numeroCategoria;
    }

    public void setNumeroCategoria(int numeroCategoria)
    {
	this.numeroCategoria = numeroCategoria;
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