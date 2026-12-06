import scala.collection.mutable
import scala.io.Source

object Day06 extends App {
  val in = Source.fromFile("day06.in").getLines.map { case s"$l-$ls" =>
    (l.toInt, ls.split(",").toList.map(_.toInt))
  }.toList

  val adjs = in.foldLeft(Map.empty[Int, List[Int]].withDefaultValue(Nil)) { case (acc, (k, vs)) =>
    acc + (k -> (vs ++ acc(k))) ++ vs.map(v => v -> (k :: acc(v)))
  }

  val sqSide = Math.sqrt(adjs.size).toInt
  val (corner, List(cornerAdj1, cornerAdj2)) = adjs.find(_._2.length == 2).head

  val grid = Array.ofDim[Int](sqSide, sqSide)
  val seen = mutable.Map[Int, (Int, Int)]()

  def place(i: Int, j: Int, value: Int): Unit = {
    grid(i)(j) = value
    seen(value) = (i, j)
  }
  place(0, 0, corner)
  place(0, 1, cornerAdj1)
  place(1, 0, cornerAdj2)

  for (i <- 2 until sqSide; k <- 0 to i) {
    place(
      i - k,
      k,
      if (k == 0)
        adjs(grid(i - k - 1)(k))
          .diff(adjs(grid(i - k - 2)(k + 1)))
          .filterNot(seen.contains).head
      else adjs(grid(i - k)(k - 1)).filterNot(seen.contains).head
    )
  }
  for (j <- 1 until sqSide; k <- 0 until sqSide - j) {
    place(
      sqSide - 1 - k,
      j + k,
      adjs(grid(sqSide - 1 - k)(j + k - 1)).filterNot(seen.contains).head
    )
  }

  println(grid(sqSide / 2)(sqSide / 2))

  val rotations: List[((Int, Int)) => (Int, Int)] = List(
    (x, y) => (x, y), // Identity
    (x, y) => (-y, x), // Rotate 90 deg
    (x, y) => (-x, -y), // Rotate 180 deg
    (x, y) => (y, -x), // Rotate 270 deg
    (x, y) => (x, -y), // Mirror X
    (x, y) => (-x, y), // Mirror Y
    (x, y) => (y, x), // Mirror diagonal
    (x, y) => (-y, -x) // Mirror anti-diagonal
  )

  def findTransform(from: List[(Int, Int)], to: List[(Int, Int)]): ((Int, Int)) => (Int, Int) =
    rotations.iterator.flatMap { rotate =>
      val (x, y) = rotate(from.head)
      val (tx, ty) = (to.head._1 - x, to.head._2 - y)
      val transform = { (p: (Int, Int)) =>
        val (rx, ry) = rotate(p)
        (rx + tx, ry + ty)
      }
      Option.when(from.map(transform) == to)(transform)
    }.next()

  val transform = findTransform(List(seen(1), seen(2), seen(3)), List((47, 30), (29, 59), (56, 35)))
  println(transform(seen(2026)))
}
