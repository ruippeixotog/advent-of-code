import scala.io.Source

object Day02 extends App {
  val colors = "roygbv"
  val in = Source.fromFile("day02.in").mkString.trim

  val colorIdx = colors.zipWithIndex.toMap

  def process(cmds: List[Char], pos: Int = 0, curr: Int = 0): Int = cmds match {
    case c :: cmds =>
      process(cmds, colorIdx(c), curr + (colorIdx(c) - pos + colors.length - 1) % colors.length + 1)
    case Nil => curr
  }

  println(process(in.toList))

  val hist = in.toList.groupBy(identity).mapValues(_.size).toMap
  val changesDist = (colors.head +: colors.tail.reverse).map(hist.get).foldLeft(0, 0) {
    case ((dist, acc), None) => (dist, acc + 1)
    case ((dist, acc), Some(cnt)) => (dist + cnt * colors.length - acc, 1)
  }
  println(changesDist._1)
}
