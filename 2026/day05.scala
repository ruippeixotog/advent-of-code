import scala.io.Source

object Day05 extends App {
  val in = Source.fromFile("day05.in").mkString.trim.drop(1).dropRight(1).split("\\] \\[").toList

  def press(value: Int, cmd: String): Int = cmd match {
    case "bksp" => value / 10
    case "oct" => value.toOctalString.toInt
    case s"$a->$b" => value.toString.replace(a, b).toInt
    case s"/$a" => value / a.toInt
    case s"*$a" => value * a.toInt
    case a => if (value == 0) a.toInt else (value + a).toInt
  }

  def pressN(value: Int, n: Int, cnt: Int = 0): Set[Int] =
    if (cnt == n) Set(value)
    else in.map(cmd => pressN(press(value, cmd), n, cnt + 1)).reduce(_ ++ _)

  println(pressN(0, 3).sum)

  def pressTrim(value: Int, cmd: String): Int = {
    val next = press(value, cmd)
    if (next >= 10000) value else next
  }

  def pressTrimAny(toExpand: List[Int], explored: Set[Int] = Set()): Set[Int] = toExpand match {
    case Nil => explored
    case value :: rest if explored(value) => pressTrimAny(rest, explored)
    case value :: rest => pressTrimAny(rest ++ in.map(pressTrim(value, _)), explored + value)
  }

  println(pressTrimAny(List(0)).sum)
}
