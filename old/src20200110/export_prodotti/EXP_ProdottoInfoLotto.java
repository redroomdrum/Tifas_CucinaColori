package export_prodotti;

import java.util.TreeMap;

/**
 *
 * @author t.bernasconi
 */
public class EXP_ProdottoInfoLotto 
{
    private String codice = "";
    private String nome = "";
    private String fornitore = "";
    private String tipo = "";
    private String classe = "";
    private TreeMap<String, Double> tmLotto2qta = new TreeMap<>();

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

    public String getTipo()
    {
        return tipo;
    }

    public void setTipo(String tipo)
    {
        this.tipo = tipo;
    }

    public String getClasse()
    {
        return classe;
    }

    public void setClasse(String classe)
    {
        this.classe = classe;
    }

    public TreeMap<String, Double> getTmLotto2qta()
    {
	return tmLotto2qta;
    }
    
    public void addLottoQta(String lotto, Double qta)
    {
	tmLotto2qta.put(lotto, qta);
    }
}