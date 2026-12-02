import scala.io.Source

object Day01 extends App {
  val in = Source.fromFile("day01.in").getLines.map(_.toInt).toList

  val processed = in.groupBy(identity).mapValues(_.length).toList.sortBy(_._2)

  println(processed.takeRight(3).map(_._1).product)
  println(processed.take(3).map(_._1).product)
}
