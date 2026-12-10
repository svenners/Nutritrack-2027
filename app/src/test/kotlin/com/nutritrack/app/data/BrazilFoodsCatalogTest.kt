package com.nutritrack.app.data

import org.junit.Assert.assertTrue
import org.junit.Test

class BrazilFoodsCatalogTest {

    @Test
    fun `diacritic insensitive Portuguese queries find Brazilian foods`() {
        val paoDeQueijo = PublicFoodDataSource.searchLocalCatalog("pao de queijo")
        assertTrue(
            "Expected Pão de Queijo when searching without accents",
            paoDeQueijo.any { it.id == "br_zs_pao_de_queijo" }
        )

        val feijaoPreto = PublicFoodDataSource.searchLocalCatalog("feijao preto")
        assertTrue(
            "Expected Feijão Preto when searching without accents",
            feijaoPreto.any { it.id == "br_feijao_preto" }
        )

        val acai = PublicFoodDataSource.searchLocalCatalog("acai")
        assertTrue(
            "Expected Açaí when searching without accents",
            acai.any { it.id == "br_acai_puro" }
        )
    }

    @Test
    fun `Brazil Zona Sul filter returns Brazilian catalog items`() {
        val results = PublicFoodDataSource.searchLocalCatalog("", "Brazil / Zona Sul")
        assertTrue("Expected at least 50 Brazilian & Zona Sul items", results.size >= 50)
        assertTrue(
            "Expected Zona Sul juice with verified barcode 7898274523683",
            results.any { it.barcode == "7898274523683" }
        )
    }
}
