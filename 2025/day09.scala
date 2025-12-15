import scala.io.Source

object Day09 extends App {
  val in = Source.fromFile("day09.in").getLines.map { case s"$x,$y" =>
    (x.toLong, y.toLong)
  }.toVector

  inline def area(i: Int, j: Int): Long =
    ((in(i)(0) - in(j)(0)).abs + 1) * ((in(i)(1) - in(j)(1)).abs + 1)

  val pairs = {
    for (i <- 0 until in.length - 1; j <- i + 1 until in.length) yield (i, j, area(i, j))
  }.sortBy(-_._3)

  println(pairs.head._3)

  val edges = in.indices.map { i =>
    val (x1, y1) = in(i)
    val (x2, y2) = in((i + 1) % in.length)
    (x1.min(x2), x1.max(x2), y1.min(y2), y1.max(y2))
  }

  inline def checkValid(i: Int, j: Int): Boolean = {
    val xMin = in(i)(0).min(in(j)(0))
    val xMax = in(i)(0).max(in(j)(0))
    val yMin = in(i)(1).min(in(j)(1))
    val yMax = in(i)(1).max(in(j)(1))

    edges.forall { (xeMin, xeMax, yeMin, yeMax) =>
      xeMax <= xMin || xeMin >= xMax || yeMin >= yMax || yeMax <= yMin
    }
  }

  println(pairs.iterator.filter { (i, j, _) => checkValid(i, j) }.next()._3)
}
