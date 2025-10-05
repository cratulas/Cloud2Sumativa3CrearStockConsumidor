package com.inventario.stock.consumer.create;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class DaoStockConsumer {

  public void upsertCreate(long productoId, long bodegaId, int stock) throws Exception {
    String sql = """
      MERGE INTO STOCK_BODEGA d
      USING (SELECT ? AS PRODUCTO_ID, ? AS BODEGA_ID, ? AS CANT FROM dual) s
      ON (d.PRODUCTO_ID = s.PRODUCTO_ID AND d.BODEGA_ID = s.BODEGA_ID)
      WHEN MATCHED THEN UPDATE SET d.STOCK = NVL(d.STOCK,0) + s.CANT
      WHEN NOT MATCHED THEN INSERT (PRODUCTO_ID, BODEGA_ID, STOCK)
        VALUES (s.PRODUCTO_ID, s.BODEGA_ID, s.CANT)
      """;
    try (Connection con = OracleWallet.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setLong(1, productoId);
      ps.setLong(2, bodegaId);
      ps.setInt(3, stock);
      ps.executeUpdate();
    }
  }
}
