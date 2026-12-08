import scala.io.Source

object Day08 extends App {
  val (inSeed, inStart, inLen) = Source.fromFile("day08.in").mkString.trim match {
    case s"Seed: $seed\nPassword start: $start\nPassword length: $len" =>
      (seed, start.toInt, len.toInt)
  }

  // https://oeis.org/A002024
  def a002024(n: Long) = Math.floor((1 + Math.sqrt(1 + 8 * n)) / 2).toLong

  def getLetter(seed: String, idx: Long): Char = {
    if (idx < seed.length.toLong) seed(idx.toInt)
    else {
      val startIdx = a002024(idx - seed.length) - 1
      val rem = idx - seed.length - startIdx * (startIdx + 1) / 2
      getLetter(seed, 2 * startIdx - rem)
    }
  }

  def getSubstring(seed: String, start: Long, len: Long): String =
    (start until start + len).map(getLetter(seed, _)).mkString

  println(getSubstring(inSeed, inStart - 1, inLen))
  println(getSubstring(inSeed, 100000000000000L + inStart - 1, inLen))
}
