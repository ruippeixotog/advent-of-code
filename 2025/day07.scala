import scala.io.Source

object Day07 extends App {
  val in = Source.fromFile("day07.in").getLines.map(_.toVector).toVector

  def run(i: Int, js: Map[Int, Long], cnt: Int = 0): (Int, Map[Int, Long]) = {
    if (i >= in.length) return (cnt, js)
    else {
      val newCnt = cnt + js.count((j, _) => in(i)(j) == '^')

      val newJs = js.foldLeft(Map[Int, Long]().withDefaultValue(0L)) { case (acc, (j, comb)) =>
        val entries = if (in(i)(j) == '^') List(j - 1, j + 1) else List(j)
        entries.foldLeft(acc)((acc, j) => acc.updated(j, acc(j) + comb))
      }

      run(i + 1, newJs, newCnt)
    }
  }

  val (splitterCount, heatMap) = run(0, Map(in(0).indexOf('S') -> 1L))
  println(splitterCount)
  println(heatMap.values.sum)
}
