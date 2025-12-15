import scala.io.Source
import scala.collection.mutable

object Day10 extends App {
  val patt = """\[([.#]+)\]((?: \(\d+(?:,\d+)*\))+) \{(\d+(?:,\d+)*)\}""".r

  val in = Source.fromFile("day10.in").getLines.map { case patt(targetStr, buttonsStr, joltsStr) =>
    val target = targetStr.zipWithIndex.collect { case ('#', i) => i }.toList
    val buttons = buttonsStr.trim.split(" ").map { case s"($parts)" =>
      parts.split(",").map(_.toInt).toList
    }.toVector
    val jolts = joltsStr.split(",").map(_.toInt).toVector
    (target, buttons, jolts)
  }.toList

  def solve1(buttons: Vector[List[Int]], target: List[Int]): Iterator[Seq[Int]] = {
    val targetMask = target.map(1 << _).sum
    val buttonsMasks = buttons.map(_.map(1 << _).sum)

    (0 to buttons.length).iterator.flatMap { k =>
      (0 until buttons.length).combinations(k).filter { bIdxs =>
        bIdxs.map(buttonsMasks).fold(0)(_ ^ _) == targetMask
      }
    }
  }

  println(in.map { case (ts, bs, _) => solve1(bs, ts).next().size }.sum)

  def memoize[I, O](f: I => O): I => O = new mutable.HashMap[I, O]() {
    override def apply(key: I) = getOrElseUpdate(key, f(key))
  }

  def solve2(buttons: Vector[List[Int]], jolts: Vector[Int]): Int = {
    lazy val aux: Vector[Int] => Option[Int] = memoize { jolts =>
      if (jolts.forall(_ == 0)) Some(0)
      else if (jolts.exists(_ < 0)) None
      else {
        val target = jolts.zipWithIndex.collect { case (v, i) if v % 2 == 1 => i }.toList
        solve1(buttons, target).flatMap { sol =>
          val newJolts = sol.flatMap(buttons).foldLeft(jolts) { (jolts, b) =>
            jolts.updated(b, jolts(b) - 1)
          }
          aux(newJolts.map(_ / 2)).map(2 * _ + sol.length)
        }.minOption
      }
    }
    aux(jolts).get
  }

  println(in.map { case (_, bs, js) => solve2(bs, js) }.sum)
}
