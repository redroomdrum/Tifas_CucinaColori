package schede;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author t.bernasconi
 */
public class ProdottoScheda 
{
    private String codice = "";
    private String nome = "";
    private String fornitore = "";
    private String tipo = "";
    private boolean sicurezza = false;
    private boolean tecnica = false;
    private String versione = "";
    private LocalDate data = null;

    public String getCodice()
    {
	return codice;
    }

    public void setCodice(String codice)
    {
	this.codice = codice;
    }

    public String getNome()
    {
	return nome;
    }

    public void setNome(String nome)
    {
	this.nome = nome;
    }

    public String getFornitore()
    {
	return fornitore;
    }

    public void setFornitore(String fornitore)
    {
	this.fornitore = fornitore;
    }

    public String getVersione()
    {
	return versione;
    }

    public void setVersione(String versione)
    {
	this.versione = versione;
    }

    public LocalDate getData()
    {
	return data;
    }

    public void setData(LocalDate data)
    {
	this.data = data;
    }
    
    public void setData(String data, String formatter)
    {
	this.data = LocalDate.parse(data, DateTimeFormatter.ofPattern(formatter));
    }

    public String getTipo()
    {
	return tipo;
    }

    public void setTipo(String tipo)
    {
	this.tipo = tipo;
    }

    public boolean hasSicurezza()
    {
	return sicurezza;
    }

    public void setSicurezza(boolean sicurezza)
    {
	this.sicurezza = sicurezza;
    }

    public boolean hasTecnica()
    {
	return tecnica;
    }

    public void setTecnica(boolean tecnica)
    {
	this.tecnica = tecnica;
    }
}