import scala.io.Source
import scala.collection.mutable

object Day11 extends App {
  val in = Source.fromFile("day11.in").getLines.map { case s"$dev: $outs" =>
    (dev, outs.split(" ").toList)
  }.toMap

  val mem = mutable.Map[(String, String, Set[String]), Long]()

  def dfs(curr: String, to: String, reqs: Set[String]): Long =
    if (curr == to && reqs.isEmpty) 1
    else if (curr == to) 0
    else mem.getOrElseUpdate((curr, to, reqs), in(curr).map(dfs(_, to, reqs - curr)).sum)

  println(dfs("you", "out", Set()))
  println(dfs("svr", "out", Set("fft", "dac")))
}
