import scala.io.Source

object Day03 extends App {
  val in = Source.fromFile("day03.in").getLines.map(_.toVector).toVector

  def check(i: Int, j: Int): Boolean =
    i >= 0 && j >= 0 && i < in.length && j < in(i).length && in(i)(j) == '#'

  val squares = for {
    i <- in.indices
    j <- in(i).indices
    if in(i)(j) == '#'
    di <- 1 to in.length
    dj <- 0 to in.length
    if check(i + di, j + dj) && check(i + di + dj, j + dj - di) && check(i + dj, j - di)
  } yield (i, j, di, dj)

  println(squares.count((_, _, _, dj) => dj == 0))
  println(squares.length)
}
