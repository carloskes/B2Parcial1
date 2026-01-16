import cats.effect.{IO, IOApp}
import fs2.*
import fs2.io.file.{Files, Path}

import scala.math.abs

case class Meteorologia(
                         estacion: String,
                         tipo: String,
                         precipitacion: Double,
                         viento: Double
                       )

object Main extends IOApp.Simple {

  val ruta = Path("src/main/resources/meteorologia.csv")

  val run: IO[Unit] = {

    val lectura =
      Files[IO]
        .readAll(ruta)
        .through(text.utf8.decode)
        .through(text.lines)
        .drop(1)              // quitar encabezado
        .filter(_.nonEmpty)
        .map { linea =>
          val p = linea.split(";")
          Meteorologia(
            p(0),
            p(1),
            p(2).toDouble,
            p(3).toDouble
          )
        }
        .compile
        .toList

    lectura.flatMap { datos =>

      val vientos = datos.map(_.viento)
      val xmax = vientos.max
      val xmin = vientos.min
      val muViento = vientos.sum / vientos.size
      val cd = (xmax - muViento) / (muViento - xmin)

      val precipitaciones = datos.map(_.precipitacion)
      val muPre = precipitaciones.sum / precipitaciones.size
      val n = precipitaciones.size

      val delta3 =
        precipitaciones
          .map(x => math.pow(abs(x - muPre), 3))
          .sum / n

      IO.println("Resultados:") *>
        IO.println(f"Coeficiente de desbalance de viento: $cd%.4f") *>
        IO.println(f"Momento absoluto orden 3 de la precipitacion: $delta3%.4f")
    }
  }
}
