package tecnorescate.framework;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReglasTest {

    @Test
    void nombreClaseConvierteSnakeCase() {
        assertEquals("reglas.ReglasDonante", Reglas.nombreClase("donante"));
        assertEquals("reglas.ReglasGrupoFp", Reglas.nombreClase("grupo_fp"));
        assertEquals("reglas.ReglasArticuloMercadillo", Reglas.nombreClase("articulo_mercadillo"));
    }
}
