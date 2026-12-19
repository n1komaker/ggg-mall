$(window).scroll(function(event) {
  var hi = $(document).scrollTop();
  console.log(hi)
})
var myswiper = new Swiper(".swiper_section_second_list_left", {
  prevButton: '.swiper-button-prev',
  nextButton: '.swiper-button-next',
  loop: true,
  simulateTouch: false,
  onlyExternal: true,
  observer: true,
  observeParents: true
})
var myswiper2 = new Swiper(".swiper_section_find_center_list", {
  prevButton: '.swiper-button-prev',
  nextButton: '.swiper-button-next',
  loop: true,
  autoplay: 3000,
  pagination: ".swiper-pagination",
  effect: 'fade'
})
var myswiper3 = new Swiper(".swiper_section_ling_right_list", {
  prevButton: '.swiper-button-prev',
  nextButton: '.swiper-button-next',
  loop: true,
  autoplay: 3000,
  pagination: ".swiper-pagination",
  effect: 'fade'

})
// 倒计时：严格按北京时间（UTC+8）每天 14:00 开始、15:00 结束
(function() {
  function pad(n) { return n < 10 ? "0" + n : String(n); }
  function updateSeckillCountdown() {
    var BJ_OFFSET_MS = 8 * 3600 * 1000;
    var bjNowMs = Date.now() + BJ_OFFSET_MS;
    var bjNow = new Date(bjNowMs);
    var y = bjNow.getUTCFullYear();
    var m = bjNow.getUTCMonth();
    var d = bjNow.getUTCDate();
    var startTodayMs = Date.UTC(y, m, d, 14, 0, 0);
    var endTodayMs = Date.UTC(y, m, d, 15, 0, 0);
    var targetMs, suffix;
    if (bjNowMs >= startTodayMs && bjNowMs < endTodayMs) {
      // 北京时间 14:00 ~ 15:00 抢购进行中：倒计时至 15:00 结束
      targetMs = endTodayMs;
      suffix = "后结束";
    } else if (bjNowMs < startTodayMs) {
      // 北京时间今日 14:00 前：倒计时至今日 14:00 开始
      targetMs = startTodayMs;
      suffix = "后开始";
    } else {
      // 北京时间今日 15:00 后：倒计时至明日 14:00 开始
      targetMs = Date.UTC(y, m, d + 1, 14, 0, 0);
      suffix = "后开始";
    }
    var diff = Math.max(0, Math.floor((targetMs - bjNowMs) / 1000));
    var hours = Math.floor(diff / 3600);
    var minutes = Math.floor((diff % 3600) / 60);
    var seconds = diff % 60;
    $(".section_second_header_right_hours").text(pad(hours));
    $(".section_second_header_right_minutes").text(pad(minutes));
    $(".section_second_header_right_second").text(pad(seconds));
    $("#seckillStatusText").text(suffix);
    $(".section_second_header_right p").last().text(suffix);
  }
  updateSeckillCountdown();
  setInterval(updateSeckillCountdown, 1000);
})();
//秒杀图片上移 文字变红
$(".swiper_section_second_list_left li p").mouseover(function() {
  $(this).css("color", "#F90013");

  $(this).prev().stop().animate({
    marginTop: "0px",
    marginBottom: "8px",

  }, 500)
}).mouseout(function() {
  $(this).css("color", "#999")
  $(this).prev().stop().animate({
    marginTop: "8px",
    marginBottom: "0px",

  }, 500)
})
$(".swiper_section_second_list_left li img").mouseover(function() {
  $(this).next().css("color", "#F90013");

  $(this).stop().animate({
    marginTop: "0px",
    marginBottom: "8px",

  }, 500)
}).mouseout(function() {
  $(this).next().css("color", "#999")
  $(this).stop().animate({
    marginTop: "8px",
    marginBottom: "0px",

  }, 500)
})
//秒杀左侧轮播按钮
$(".swiper_section_second_list_left").mouseover(function() {
  $(".second_list").css("display", "block")
}).mouseout(function() {
  $(".second_list").css("display", "none")
})
//发现center轮播按钮
$(".swiper_section_find_center_list").mouseover(function() {
  $(".center_list").css("display", "block")
  console.log("aaa")
}).mouseout(function() {
  $(".center_list").css("display", "none")
  console.log("bbb")

})
//觅me轮播按钮

$(".swiper_section_ling_right_list").mouseover(function() {
  $(".right_list1").css("display", "block")
  $(".right_list2").css("display", "block")
  console.log("aaa")
}).mouseout(function() {
  $(".right_list1").css("display", "none")
  $(".right_list2").css("display", "none")
  console.log("bbb")

})
//秒杀右侧图片小轮播
$(".section_second_list_right_button p").mouseover(function() {
  $(".section_second_list_right_button p").removeClass('section_second_list_right_button_active')
  $(this).addClass("section_second_list_right_button_active")
  console.log($(this).index());
  var other = $(this).siblings().index()
  $(".section_second_list_right li").eq(other).animate({
    opacity: 0
  }, 1)
  $(".section_second_list_right li").eq($(this).index()).animate({
    opacity: 1
  }, 200)
})
//寻找图片左移
$(".section_find_left_list ul li").mouseover(function() {
  $(this).children('img').stop().animate({
    right: "20px"

  }, 300)
}).mouseout(function() {
  $(this).children('img').stop().animate({
    right: "10px"
  }, 300)
})
//领券中心图片右移
$(".section_ling_left_list ul li").mouseover(function() {
  $(this).children('img').stop().animate({
    left: "55px"
  }, 400)

}).mouseout(function() {
  $(this).children('img').stop().animate({
    left: "40px"
  }, 400)
})
//排行榜选项卡
$(".section_find_right_list_ul li").mouseover(function() {
  var a = ($(this).index() - 1) * 78 + 10

  $(".section_find_right_list_ul li").children('ol').removeClass("active")
  $(this).children('ol').addClass("active")
  $(".xiahua").stop().animate({
    left: a + "px"
  }, 300)
})
