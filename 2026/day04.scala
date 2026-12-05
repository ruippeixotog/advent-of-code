import scala.io.Source

object Day04 extends App {
  val in = Source.fromFile("day04.in").getLines.toList

  def trySize(code: String, insSize: Int): Boolean = {
    def aux(ass: Map[Int, Char], idx: Int): Boolean = {
      if (idx >= code.length) true
      else
        (code(idx), ass.getOrElse(idx % insSize, code(idx % insSize))) match {
          case ('?', _) => aux(ass, idx + 1)
          case (c, '?') => aux(ass + ((idx % insSize) -> c), idx + 1)
          case (c, ci) if c != ci => false
          case _ => aux(ass, idx + 1)
        }
    }
    aux(Map(), insSize)
  }

  def solve(code: String, insSize: Int = 1): Int =
    if (trySize(code, insSize)) insSize
    else solve(code, insSize + 1)

  println(in.map(solve(_)).sum)
  println(solve(in.mkString.trim))
}
