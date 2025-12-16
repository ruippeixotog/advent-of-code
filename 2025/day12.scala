import scala.io.Source

object Day12 extends App {
  val in = Source.fromFile("day12.in").mkString.split("\n\n").last.split("\n").map {
    case s"${h}x${w}: $ns" => (h.toInt, w.toInt, ns.split(" ").map(_.toInt).toList)
  }.toList

  println(in.filter { (h, w, ns) => h * w >= ns.sum * 9 }.length)
}
