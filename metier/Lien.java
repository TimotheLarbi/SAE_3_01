package SAE_3_01.metier;

public record Lien(EnumTypeLien type, Classe source, Classe cible, EnumSens sens, String multSource, String multCible, String roleSource, String roleCible, Classe classeAssociation)
{
    public Lien
    {
        if (type == null || source == null || cible == null)
            throw new IllegalArgumentException("Un lien doit avoir un type, une source et une cible");

        if (sens == null)
            sens = EnumSens.AUCUN;
    }
}